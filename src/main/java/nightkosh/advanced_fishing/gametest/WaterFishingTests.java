package nightkosh.advanced_fishing.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biomes;
import nightkosh.advanced_fishing.core.AFTLootTables;
import nightkosh.advanced_fishing.core.CatchManager;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static nightkosh.advanced_fishing.gametest.fishing.FishingTestHelper.*;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class WaterFishingTests {

    static void biomes(GameTestHelper helper) {
        var level = helper.getLevel();
        var registry = level.registryAccess().lookupOrThrow(Registries.BIOME);
        var groups = Map.ofEntries(
                Map.entry(Set.of("cod", "sandy_bass"), List.of(Biomes.DESERT, Biomes.BADLANDS, Biomes.ERODED_BADLANDS,
                        Biomes.WOODED_BADLANDS, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA)),
                Map.entry(Set.of("cod", "snowy_walleye"), List.of(Biomes.SNOWY_PLAINS, Biomes.ICE_SPIKES,
                        Biomes.SNOWY_TAIGA, Biomes.GROVE, Biomes.SNOWY_SLOPES, Biomes.FROZEN_RIVER)),
                Map.entry(Set.of("cod", "piranha"), List.of(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE)),
                Map.entry(Set.of("cod", "ruffe"), List.of(Biomes.SWAMP, Biomes.MANGROVE_SWAMP)),
                Map.entry(Set.of("cod", "salmon", "red_shroomfin", "brown_shroomfin"), List.of(Biomes.MUSHROOM_FIELDS)),
                Map.entry(Set.of("ender_shad", "pearl_sardine", "chorus_koi"), List.of(Biomes.THE_END, Biomes.END_HIGHLANDS,
                        Biomes.END_MIDLANDS, Biomes.END_BARRENS, Biomes.SMALL_END_ISLANDS)),
                Map.entry(Set.of("squid_glow", "specular_snapper"), List.of(Biomes.DEEP_DARK)),
                Map.entry(Set.of("armored_cod", "dripstone_pufferfish", "cave_trout"), List.of(Biomes.DRIPSTONE_CAVES)),
                Map.entry(Set.of("frostspine", "glacial_catfish", "frostfang"), List.of(Biomes.ICE_CAVES)),
                Map.entry(Set.of("mud_tuna", "mossy_eel", "ray_bloomtail"), List.of(Biomes.LUSH_CAVES)),
                Map.entry(Set.of("bone_fish", "geyser_salmon", "sulfurspine"), List.of(Biomes.SULFUR_CAVES)));
        groups.forEach((fish, keys) -> keys.forEach(key -> {
            var biome = registry.getOrThrow(key);
            var result = CatchManager.getWaterFish(params(helper, -5), level, biome, 64, -5);
            helper.assertTrue(result.size() == 1 && fish.contains(name(result.getFirst())), key + " yielded " + result);
        }));

        var ocean = Set.of("angelfish", "squid", "blue_jellyfish", "pufferfish");
        var snowy = Set.of("cod", "snowy_walleye");
        for (var key : List.of(Biomes.OCEAN, Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.COLD_OCEAN,
                Biomes.DEEP_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.BEACH,
                Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN, Biomes.SNOWY_BEACH)) {
            var biome = registry.getOrThrow(key);
            var result = CatchManager.getWaterFish(params(helper, -5), level, biome, 64, -5);
            boolean both = key == Biomes.FROZEN_OCEAN || key == Biomes.DEEP_FROZEN_OCEAN || key == Biomes.SNOWY_BEACH;
            helper.assertTrue(result.size() == (both ? 2 : 1)
                    && result.stream().anyMatch(stack -> ocean.contains(name(stack)))
                    && (!both || result.stream().anyMatch(stack -> snowy.contains(name(stack)))), key + " yielded " + result);
        }
        helper.succeed();
    }

    static void fallback(GameTestHelper helper) {
        var level = helper.getLevel();
        var registry = level.registryAccess().lookupOrThrow(Registries.BIOME);
        helper.assertTrue(AFTLootTables.FISHING_VANILLA.equals(Identifier.withDefaultNamespace("gameplay/fishing/fish")),
                "Fallback must use the vanilla fish-only table");
        for (int luck = -30; luck <= 6; luck++) {
            var result = CatchManager.getWaterFish(params(helper, luck), level, registry.getOrThrow(Biomes.PLAINS), 64, luck);
            helper.assertTrue(result.size() == 1 && Set.of("cod", "salmon", "catfish", "pike", "explosive_crucian")
                    .contains(name(result.getFirst())), "Default catch at luck " + luck + ": " + result);
            var vanilla = CatchManager.getFishOrVanilla(params(helper, luck), level, Identifier.withDefaultNamespace("empty"));
            helper.assertTrue(vanilla.size() == 1 && Set.of("cod", "salmon", "pufferfish", "tropical_fish")
                    .contains(name(vanilla.getFirst())), "Vanilla fallback at luck " + luck + ": " + vanilla);
        }
        helper.succeed();
    }

}
