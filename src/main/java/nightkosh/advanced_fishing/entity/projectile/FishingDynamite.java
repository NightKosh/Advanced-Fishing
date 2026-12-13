package nightkosh.advanced_fishing.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.GeyserParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.util.FakePlayer;
import nightkosh.advanced_fishing.core.AFAdvancements;
import nightkosh.advanced_fishing.core.AFEntities;
import nightkosh.advanced_fishing.core.AFItems;
import nightkosh.advanced_fishing.core.CatchManager;

import javax.annotation.Nonnull;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class FishingDynamite extends ThrowableItemProjectile {

    private static final int ADDITIONAL_FISH_COUNT = 5;
    private static final float LUCK = -1;
    private static final ExplosionDamageCalculator DAMAGE_CALCULATOR = new ExplosionDamageCalculator() {
        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity, float exposure) {
            return Math.min(4, super.getEntityDamageAmount(explosion, entity, exposure));
        }
    };

    public FishingDynamite(EntityType<? extends FishingDynamite> type, Level level) {
        super(type, level);
    }

    public FishingDynamite(Level level, LivingEntity owner, ItemStack stack) {
        super(AFEntities.FISHING_DYNAMITE.get(), owner, level, stack);
    }

    public FishingDynamite(Level level, double x, double y, double z, ItemStack stack) {
        super(AFEntities.FISHING_DYNAMITE.get(), x, y, z, level, stack);
    }

    @Nonnull
    @Override
    protected Item getDefaultItem() {
        return AFItems.FISHING_DYNAMITE.get();
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel && !isRemoved()) {
            if (isFishingFluid(blockPosition())) {
                explode(blockPosition());
                return;
            }
            // Detect any fluid along the whole step, including shallow flowing fluids.
            // Match the gravity and drag applied by ThrowableProjectile before it moves.
            var movement = getDeltaMovement();
            if (!isNoGravity()) {
                movement = movement.add(0, -getGravity(), 0);
            }
            movement = movement.scale(isInWater() ? 0.8F : getAirDrag());
            var hit = level().clip(new ClipContext(
                    position(), position().add(movement), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
            if (hit.getType() != HitResult.Type.MISS &&
                    isFishingFluid(hit.getBlockPos())) {
                var entityHit = ProjectileUtil.getEntityHitResult(
                        level(), this, position(), hit.getLocation(),
                        getBoundingBox().expandTowards(movement).inflate(1),
                        this::canHitEntity);
                if (entityHit == null ||
                        position().distanceToSqr(hit.getLocation()) < position().distanceToSqr(entityHit.getLocation())) {
                    setPos(hit.getLocation());
                    explode(hit.getBlockPos());
                    return;
                }
            }
        }
        super.tick();
        if (!isRemoved() && level() instanceof ServerLevel) {
            if (isFishingFluid(blockPosition())) {
                explode(blockPosition());
            } else if (tickCount > 1200) {
                discard();
            }
        }
    }

    @Override
    protected void onHit(@Nonnull HitResult hit) {
        super.onHit(hit);
        if (!isRemoved() && level() instanceof ServerLevel) {
            setPos(hit.getLocation());
            explode(blockPosition());
        }
    }

    private boolean isFishingFluid(BlockPos pos) {
        var fluid = level().getFluidState(pos);
        return !fluid.isEmpty() && !fluid.is(FluidTags.LAVA);
    }

    private void explode(BlockPos fluidPos) {
        if ((level() instanceof ServerLevel serverLevel) && !isRemoved()) {
            boolean fishing = isFishingFluid(fluidPos);
            serverLevel.explode(this, null, DAMAGE_CALCULATOR,
                    getX(), getY(), getZ(), 1, false, Level.ExplosionInteraction.NONE);
            if (fishing) {
                serverLevel.sendParticles(new GeyserParticleOptions(ParticleTypes.GEYSER, 1),
                        getX(), getY(), getZ(), 1, 0, 0, 0, 0);

                var lootBuilder = new LootParams.Builder(serverLevel)
                        .withParameter(LootContextParams.THIS_ENTITY, this)
                        .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, getOwner())
                        .withParameter(LootContextParams.ORIGIN, position())
                        .withParameter(LootContextParams.TOOL, getItem())
                        .withLuck(LUCK);
                int itemsCount = 2 + this.random.nextInt(ADDITIONAL_FISH_COUNT);
                for (int i = 0; i < itemsCount; i++) {
                    var catches = CatchManager.getWaterCatch(lootBuilder, serverLevel, fluidPos, LUCK, false);
                    if (!catches.isEmpty()) {
                        var stack = catches.get(random.nextInt(catches.size())).copyWithCount(1);
                        var drop = new ItemEntity(serverLevel, getX(), getY() + 0.2, getZ(), stack);
                        drop.setDeltaMovement(
                                (random.nextDouble() - 0.5) * 0.3,
                                0.7,
                                (random.nextDouble() - 0.5) * 0.3);
                        drop.setDefaultPickUpDelay();
                        serverLevel.addFreshEntity(drop);
                    }
                }

                if (this.getOwner() instanceof ServerPlayer player && !(player instanceof FakePlayer)) {
                    AFAdvancements.giveAdvancement(player, serverLevel, AFAdvancements.IS_THIS_EVEN_LEGAL);
                }
            }
            discard();
        }
    }

}
