package nightkosh.advanced_fishing.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.biome.Biomes;
import nightkosh.advanced_fishing.core.AFTLootTables;
import nightkosh.advanced_fishing.core.CatchManager;

import java.util.List;
import java.util.Map;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class CaveFishingTests {

    static void run(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        for (var key : List.of(Biomes.DEEP_DARK, Biomes.SULFUR_CAVES, Biomes.DRIPSTONE_CAVES,
                Biomes.LUSH_CAVES, Biomes.ICE_CAVES)) {
            var biome = biomes.getOrThrow(key);
            for (int y : new int[]{64, 30, -60}) {
                helper.assertTrue(!CatchManager.isInDefaultCave(biome, y), key + " at Y " + y);
            }
        }

        var plains = biomes.getOrThrow(Biomes.PLAINS);
        helper.assertTrue(!CatchManager.isInDefaultCave(plains, 31), "Expected surface fishing at Y 31");
        var tables = Map.of(
                AFTLootTables.FISHING_CAVE_30, new int[]{30, 15},
                AFTLootTables.FISHING_CAVE_15, new int[]{14, 0},
                AFTLootTables.FISHING_CAVE_0, new int[]{-1, -15},
                AFTLootTables.FISHING_CAVE__15, new int[]{-16, -30},
                AFTLootTables.FISHING_CAVE__30, new int[]{-31, -45},
                AFTLootTables.FISHING_CAVE__45, new int[]{-46, -64});
        tables.forEach((table, limits) -> {
            for (int y : limits) {
                helper.assertTrue(CatchManager.isInDefaultCave(plains, y), "Expected underground fishing at Y " + y);
                helper.assertTrue(table.equals(CatchManager.getCaveTable(y)), "Expected " + table + " at Y " + y);
            }
        });
        helper.succeed();
    }

}
