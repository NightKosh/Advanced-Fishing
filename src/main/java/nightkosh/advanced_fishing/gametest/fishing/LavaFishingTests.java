package nightkosh.advanced_fishing.gametest.fishing;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import nightkosh.advanced_fishing.core.AFItems;
import nightkosh.advanced_fishing.core.AFTLootTables;
import nightkosh.advanced_fishing.core.CatchManager;

import java.util.Map;
import java.util.Set;

import static nightkosh.advanced_fishing.gametest.fishing.FishingTestHelper.*;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class LavaFishingTests {

    public static void biomes(GameTestHelper helper) {
        var level = helper.getLevel();
        var registry = level.registryAccess().lookupOrThrow(Registries.BIOME);
        var forest = Set.of("nether_sturgeon", "magma_jellyfish", "fungi_catfish", "flarefin_koi");
        var expected = Map.of(
                Biomes.BASALT_DELTAS, Set.of("bone_fish", "obsidian_bream", "withered_crucian", "blaze_pike"),
                Biomes.CRIMSON_FOREST, forest, Biomes.WARPED_FOREST, forest,
                Biomes.NETHER_WASTES, Set.of("nether_sturgeon", "magma_jellyfish", "obsidian_bream", "quartz_chub", "flarefin_koi", "blaze_pike"),
                Biomes.SOUL_SAND_VALLEY, Set.of("bone_fish", "magma_jellyfish", "withered_crucian", "flarefin_koi"));
        expected.forEach((key, fish) -> {
            var biome = registry.getOrThrow(key);
            for (int roll : new int[]{96, 97}) {
                var result = CatchManager.getLavaCatch(params(helper, 0), level, biome, 0, new FishingLuckTests.Roll(roll));
                helper.assertTrue(result.size() == 1, key + " expected one catch, got " + result);
                var stack = result.getFirst();
                boolean treasure = stack.is(Items.WITHER_SKELETON_SKULL) || stack.is(AFItems.getBlazingFishingPole());
                helper.assertTrue(roll == 97 ? treasure : fish.contains(name(stack)), key + " roll " + roll + " yielded " + stack);
            }
        });
        var plains = registry.getOrThrow(Biomes.PLAINS);
        var lava = CatchManager.getLavaCatch(params(helper, -5), level, plains, -5, new FishingLuckTests.Roll(99));
        helper.assertTrue(lava.size() == 1 && Set.of("bone_fish", "obsidian_bream").contains(name(lava.getFirst())),
                "Unexpected low-luck Overworld lava catch: " + lava);
        helper.succeed();
    }

    public static void overworldTreasure(GameTestHelper helper) {
        treasure(helper, Identifier.fromNamespaceAndPath(AFTLootTables.FISHING_LAVA.getNamespace(), "gameplay/fishing/lava/treasure"), false);
    }

    public static void netherTreasure(GameTestHelper helper) {
        treasure(helper, AFTLootTables.FISHING_NETHER_TREASURE, true);
    }

    private static void treasure(GameTestHelper helper, Identifier id, boolean nether) {
        var loot = table(helper, id);
        var context = params(helper, 0).create(LootContextParamSets.FISHING);
        int plain = 0, enchanted = 0, skulls = 0;
        for (long seed = 1; seed <= 128; seed++) {
            var items = loot.getRandomItems(context, seed);
            helper.assertTrue(items.size() == 1, id + " expected one treasure for seed " + seed);
            var stack = items.getFirst();
            if (nether && stack.is(Items.WITHER_SKELETON_SKULL)) {
                skulls++;
                continue;
            }
            helper.assertTrue(stack.is(AFItems.getBlazingFishingPole()), id + " unexpected treasure " + stack);
            helper.assertTrue(stack.isDamaged() && stack.getDamageValue() >= 3 * stack.getMaxDamage() / 4,
                    id + " expected at most 25% durability, damage " + stack.getDamageValue() + " at seed " + seed);
            if (stack.isEnchanted()) enchanted++;
            else plain++;
        }
        helper.assertTrue(plain > 0 && (nether ? enchanted > 0 && skulls > 0 : enchanted == 0),
                id + " plain rods: " + plain + ", enchanted rods: " + enchanted + ", skulls: " + skulls);
        helper.succeed();
    }

}
