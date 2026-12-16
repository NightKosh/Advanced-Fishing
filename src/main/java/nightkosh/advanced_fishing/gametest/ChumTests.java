package nightkosh.advanced_fishing.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nightkosh.advanced_fishing.core.AFAdvancements;
import nightkosh.advanced_fishing.core.AFEntities;
import nightkosh.advanced_fishing.core.AFItems;
import nightkosh.advanced_fishing.entity.Chum;
import nightkosh.advanced_fishing.entity.projectile.AdvancedFishHook;
import nightkosh.advanced_fishing.entity.projectile.ChumBucket;

import java.util.List;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class ChumTests {

    private static final BlockPos TARGET = new BlockPos(1, 1, 1);

    static void bucketUses(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(TARGET)));
        var bucket = AFItems.CHUM_BUCKET.get();
        for (var hand : InteractionHand.values()) {
            player.setItemInHand(hand, new ItemStack(bucket));
            for (int use = 1; use <= 4; use++) {
                bucket.use(level, player, hand);
                var thrown = level.getEntitiesOfClass(ChumBucket.class, player.getBoundingBox().inflate(2),
                        entity -> !entity.isRemoved() && entity.getOwner() == player);
                thrown.forEach(Entity::discard);
                helper.assertTrue(thrown.size() == 1, "Expected one projectile on use " + use);
                var stack = player.getItemInHand(hand);
                if (use < 4) {
                    helper.assertTrue(stack.is(bucket) && stack.getDamageValue() == use,
                            "Expected " + use + " charges spent in " + hand + ", got " + stack.getDamageValue());
                } else {
                    helper.assertTrue(stack.is(Items.BUCKET) && stack.getCount() == 1, "Expected one empty bucket");
                }
            }
        }
        helper.succeed();
    }

    private static ChumBucket throwBucket(GameTestHelper helper) {
        var pos = Vec3.atCenterOf(helper.absolutePos(TARGET));
        var bucket = new ChumBucket(helper.getLevel(), pos.x, pos.y + 1, pos.z, new ItemStack(AFItems.CHUM_BUCKET.get()));
        bucket.setDeltaMovement(0, -1, 0);
        bucket.tick();
        return bucket;
    }

    private static List<Chum> nearby(GameTestHelper helper) {
        var bounds = new AABB(helper.absolutePos(TARGET));
        return helper.getLevel().getEntitiesOfClass(Chum.class, bounds,
                chum -> !chum.isRemoved() && bounds.contains(chum.position()));
    }

    static void water(GameTestHelper helper) {
        for (int depth : new int[]{0, 3}) {
            helper.setBlock(TARGET, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, depth));
            var bucket = throwBucket(helper);
            var chums = nearby(helper);
            try {
                helper.assertTrue(bucket.isRemoved() && chums.size() == 1, "Expected one chum for water level " + depth);
                var chum = chums.getFirst();
                chum.setDeltaMovement(0.1, -0.2, 0.1);
                chum.tick();
                helper.assertTrue(chum.getDeltaMovement().equals(Vec3.ZERO), "Chum kept drifting");
                if (depth == 0) {
                    double surface = helper.absolutePos(TARGET).getY() + 1;
                    helper.assertTrue(Math.abs(surface - chum.getY() - 0.01) < 0.001, "Chum did not float to the surface");
                }
            } finally {
                chums.forEach(Entity::discard);
            }
        }
        helper.succeed();
    }

    static void dryAndLava(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.STONE);
        helper.assertTrue(throwBucket(helper).isRemoved(), "Bucket survived a solid impact");
        helper.assertTrue(nearby(helper).isEmpty(), "Chum appeared on land");
        helper.setBlock(TARGET, Blocks.LAVA);
        var bucket = throwBucket(helper);
        helper.assertTrue(bucket.blockPosition().equals(helper.absolutePos(TARGET)), "Bucket missed lava");
        helper.assertTrue(nearby(helper).isEmpty(), "Chum appeared in lava");
        helper.succeed();
    }

    static void lifetime(GameTestHelper helper) {
        var level = helper.getLevel();
        var chum = new Chum(AFEntities.CHUM.get(), level);
        chum.setPos(Vec3.atCenterOf(helper.absolutePos(TARGET)));
        chum.tickCount = 5999;
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        chum.saveWithoutId(output);
        var restored = new Chum(AFEntities.CHUM.get(), level);
        restored.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), output.buildResult()));
        helper.assertTrue(restored.tickCount == 5999, "Saving and loading reset chum lifetime");
        restored.tick();
        helper.assertTrue(!restored.isRemoved(), "Chum expired before five minutes");
        // ServerLevel increments tickCount before ticking an entity.
        restored.tickCount++;
        restored.tick();
        helper.assertTrue(restored.isRemoved(), "Chum survived past 6000 ticks");
        helper.succeed();
    }

    static void bonus(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var origin = Vec3.atCenterOf(helper.absolutePos(TARGET));
        new TestHook(player, helper.getLevel(), origin).check(helper, 0);
        var first = helper.spawn(AFEntities.CHUM.get(), TARGET);
        try {
            new TestHook(player, helper.getLevel(), origin).check(helper, 300);
            new TestHook(player, helper.getLevel(), origin.add(0, 7, 0)).check(helper, 0);
            var second = helper.spawn(AFEntities.CHUM.get(), TARGET);
            try {
                new TestHook(player, helper.getLevel(), origin).check(helper, 300);
            } finally {
                second.discard();
            }
        } finally {
            first.discard();
        }
        helper.succeed();
    }

    static void range(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var origin = Vec3.atCenterOf(helper.absolutePos(TARGET));
        var chum = helper.spawn(AFEntities.CHUM.get(), TARGET);
        try {
            // The search box is centered on the hook's block corner and intersects the 5-block-wide chum.
            for (int offset : new int[]{-5, -4, 4, 5, 6}) {
                var pos = origin.add(offset, 0, 0);
                new TestHook(player, level, pos).check(helper, offset >= -4 && offset <= 5 ? 300 : 0);
            }
        } finally {
            chum.discard();
        }
        helper.succeed();
    }

    static void advancement(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockServerPlayerInLevel();
        var origin = Vec3.atCenterOf(helper.absolutePos(TARGET));
        var chum = helper.spawn(AFEntities.CHUM.get(), TARGET);
        try {
            var advancement = level.getServer().getAdvancements().get(AFAdvancements.FEEDING_FRENZY);
            var progress = player.getAdvancements().getOrStartProgress(advancement);
            new TestHook(player, level, origin.add(0, 7, 0)).check(helper, 0);
            helper.assertTrue(!progress.isDone(), "Distant chum awarded Feeding Frenzy");
            new TestHook(player, level, origin).check(helper, 300);
            helper.assertTrue(progress.isDone(), "Nearby chum did not award Feeding Frenzy");
        } finally {
            chum.discard();
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    private static final class TestHook extends AdvancedFishHook {
        TestHook(Player player, ServerLevel level, Vec3 pos) {
            super(player, level, 0, 0, new ItemStack(Items.FISHING_ROD));
            setPos(pos);
        }

        void check(GameTestHelper helper, int expectedBonus) {
            var initialLuck = luck;
            checkLuckAndLureSpeedBonus();
            int weather = level().isRaining() || level().isThundering() ? 100 : 0;
            helper.assertTrue(lureSpeed == expectedBonus + weather,
                    "Expected speed " + (expectedBonus + weather) + " at " + position() + ", got " + lureSpeed);
            helper.assertTrue(luck == initialLuck + (level().isThundering() ? 1 : 0), "Chum changed fishing luck");
        }
    }

}
