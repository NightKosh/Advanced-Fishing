package nightkosh.advanced_fishing.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import nightkosh.advanced_fishing.core.AFItems;

import static nightkosh.advanced_fishing.ModAdvancedFishing.LOGGER;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class NetherFortressLootTests {

    private static final int CHESTS = 512;

    static void run(GameTestHelper helper) {
        var level = helper.getLevel();
        var table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.NETHER_BRIDGE);
        helper.assertTrue(table.getPool("advanced_fishing_nether_bridge_inject") != null,
                "Missing Advanced Fishing pool in minecraft:chests/nether_bridge");

        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .create(LootContextParamSets.CHEST);
        var chest = new SimpleContainer(27);
        int hits = 0;
        // A zero seed uses the world's random source. Use fixed nonzero seeds for reproducible rolls.
        for (long seed = 1; seed <= CHESTS; seed++) {
            chest.clearContent();
            table.fill(chest, params, seed);
            boolean found = false;
            for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                var stack = chest.getItem(slot);
                if (!stack.is(AFItems.getBlazingFishingPole())) continue;
                helper.assertTrue(!found && stack.getCount() == 1, "Duplicate Blazing Fishing Poles for seed " + seed);
                helper.assertTrue(stack.isDamaged() && stack.getDamageValue() >= stack.getMaxDamage() / 2,
                        "Expected a worn Blazing Fishing Pole for seed " + seed);
                found = true;
                hits++;
            }
        }
        LOGGER.info("Blazing Fishing Pole found in {}/{} Nether Fortress chests", hits, CHESTS);
        // Allow variation around the configured 10% when vanilla changes its loot rolls.
        helper.assertTrue(hits >= CHESTS * 0.05 && hits <= CHESTS * 0.15,
                "Expected a Blazing Fishing Pole in about 10% of Nether Fortress chests, got " + hits + "/" + CHESTS);
        helper.succeed();
    }

}
