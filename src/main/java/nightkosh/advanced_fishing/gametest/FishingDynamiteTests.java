package nightkosh.advanced_fishing.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import nightkosh.advanced_fishing.api.EnumFishType;
import nightkosh.advanced_fishing.core.AFAdvancements;
import nightkosh.advanced_fishing.core.AFItems;
import nightkosh.advanced_fishing.entity.projectile.FishingDynamite;

import java.util.List;
import java.util.UUID;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class FishingDynamiteTests {

    private static final BlockPos TARGET = new BlockPos(1, 1, 1);

    private static FishingDynamite projectile(GameTestHelper helper, Vec3 offset, Vec3 velocity) {
        var pos = Vec3.atCenterOf(helper.absolutePos(TARGET)).add(offset);
        var projectile = new FishingDynamite(helper.getLevel(), pos.x, pos.y, pos.z,
                new ItemStack(AFItems.FISHING_DYNAMITE.get()));
        projectile.setDeltaMovement(velocity);
        return projectile;
    }

    private static List<ItemEntity> drops(GameTestHelper helper) {
        var bounds = new AABB(helper.absolutePos(TARGET)).inflate(1);
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, bounds, item -> !item.isRemoved());
    }

    private static void checkCatch(GameTestHelper helper, FishingDynamite projectile) {
        helper.assertTrue(projectile.isRemoved(), "Projectile remained after reaching water");
        var items = drops(helper);
        try {
            helper.assertTrue(items.size() >= 2 && items.size() <= 6, "Expected 2–6 drops, got " + items.size());
            for (var item : items) {
                var stack = item.getItem();
                helper.assertTrue(stack.getCount() == 1, "Expected a single fish per drop");
                helper.assertTrue(stack.is(AFItems.getFish(EnumFishType.GLOW_SQUID))
                                || stack.is(AFItems.getFish(EnumFishType.SPECULAR_SNAPPER)),
                        "Unexpected Deep Dark drop at -5 luck: " + stack);
            }
        } finally {
            items.forEach(Entity::discard);
        }
    }

    static void water(GameTestHelper helper) {
        helper.setBiome(Biomes.DEEP_DARK);
        helper.setBlock(TARGET, Blocks.WATER);
        for (int i = 0; i < 16; i++) {
            var projectile = projectile(helper, Vec3.ZERO, Vec3.ZERO);
            projectile.tick();
            checkCatch(helper, projectile);
        }
        helper.succeed();
    }

    static void flowingWater(GameTestHelper helper) {
        helper.setBiome(Biomes.DEEP_DARK);
        helper.setBlock(TARGET, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 7));
        var projectile = projectile(helper, new Vec3(0, 1, 0), new Vec3(0, -2, 0));
        projectile.tick();
        checkCatch(helper, projectile);
        helper.succeed();
    }

    static void lava(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.LAVA);
        var projectile = projectile(helper, new Vec3(0, 1, 0), new Vec3(0, -1, 0));
        projectile.tick();
        helper.assertTrue(!projectile.isRemoved() && projectile.blockPosition().equals(helper.absolutePos(TARGET)),
                "Projectile should enter lava without fishing");
        projectile.tick();
        helper.assertTrue(drops(helper).isEmpty(), "Unexpected catch from lava");
        helper.succeed();
    }

    static void block(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.GLASS);
        var projectile = projectile(helper, new Vec3(0, 1, 0), new Vec3(0, -1, 0));
        projectile.tick();
        helper.assertTrue(projectile.isRemoved(), "Projectile should stop at a solid block");
        helper.assertBlockPresent(Blocks.GLASS, TARGET);
        helper.assertTrue(drops(helper).isEmpty(), "Unexpected drops on dry land");
        helper.succeed();
    }

    static void entity(GameTestHelper helper) {
        var cow = helper.spawn(EntityTypes.COW, TARGET);
        try {
            float health = cow.getHealth();
            var projectile = projectile(helper, new Vec3(0, 1.5, 0), new Vec3(0, -2, 0));
            projectile.tick();
            helper.assertTrue(projectile.isRemoved(), "Projectile passed through an entity");
            float damage = health - cow.getHealth();
            helper.assertTrue(damage > 0 && damage <= 4, "Expected damage in (0, 4], got " + damage);
            helper.assertTrue(drops(helper).isEmpty(), "Unexpected catch on entity hit");
        } finally {
            cow.discard();
        }
        helper.succeed();
    }

    static void advancement(GameTestHelper helper) {
        var level = helper.getLevel();
        var advancement = level.getServer().getAdvancements().get(AFAdvancements.IS_THIS_EVEN_LEGAL);
        helper.assertTrue(advancement != null, "Missing Is This Even Legal? advancement");
        var player = helper.makeMockServerPlayerInLevel();
        try {
            var progress = player.getAdvancements().getOrStartProgress(advancement);
            helper.setBlock(TARGET, Blocks.STONE);
            var dry = projectile(helper, new Vec3(0, 1, 0), new Vec3(0, -1, 0));
            dry.setOwner(player);
            dry.tick();
            helper.assertTrue(dry.isRemoved(), "Expected dry impact before checking advancement");
            helper.assertTrue(!progress.isDone(), "Dry impact awarded fishing advancement");

            helper.setBiome(Biomes.DEEP_DARK);
            helper.setBlock(TARGET, Blocks.WATER);
            var fake = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "test-automation"));
            var automated = projectile(helper, Vec3.ZERO, Vec3.ZERO);
            automated.setOwner(fake);
            helper.assertTrue(automated.getOwner() == fake, "Missing fake player owner");
            automated.tick();
            checkCatch(helper, automated);
            helper.assertTrue(!fake.getAdvancements().getOrStartProgress(advancement).isDone(),
                    "Fake player received fishing advancement");

            var wet = projectile(helper, Vec3.ZERO, Vec3.ZERO);
            wet.setOwner(player);
            wet.tick();
            checkCatch(helper, wet);
            helper.assertTrue(progress.isDone(), "Player did not receive fishing advancement in water");
        } finally {
            drops(helper).forEach(Entity::discard);
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

}
