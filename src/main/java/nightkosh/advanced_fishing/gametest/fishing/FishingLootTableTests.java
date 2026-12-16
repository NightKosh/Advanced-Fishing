package nightkosh.advanced_fishing.gametest.fishing;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.Arrays;
import java.util.Set;

import static nightkosh.advanced_fishing.core.AFTLootTables.*;
import static nightkosh.advanced_fishing.gametest.fishing.FishingTestHelper.*;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class FishingLootTableTests {

    public static void tiers(GameTestHelper helper) {
        check(helper, FISHING, "cod", "salmon", "catfish pike", "explosive_crucian");
        check(helper, FISHING_SANDY, "cod", "sandy_bass", "golden_koi", "sunfish");
        check(helper, FISHING_SNOWY, "cod", "snowy_walleye", "frost_minnow", "glacier_anchovy");
        check(helper, FISHING_SWAMP, "cod", "ruffe", "mud_tuna", "ray_swamp");
        check(helper, FISHING_JUNGLE, "cod", "piranha", "sparkling_eel", "mandarinfish");
        check(helper, FISHING_MUSHROOM, "cod", "salmon", "red_shroomfin brown_shroomfin");
        check(helper, FISHING_OCEAN, "angelfish squid", "blue_jellyfish pufferfish", "tropical_fish", "sponge_eater");
        check(helper, FISHING_OCEAN_DEEP, "angelfish squid", "blue_jellyfish pufferfish",
                "tropical_fish abyssal_lurker", "sponge_eater angler_fish");
        check(helper, FISHING_END, "ender_shad", "pearl_sardine", "chorus_koi");
        check(helper, FISHING_DEAD, "rotten_flesh spider_eye bone_fish", "green_jellyfish", "spookyfin", "cursed_koi");
        check(helper, FISHING_LAVA, "bone_fish", "obsidian_bream", "magma_jellyfish", "blazing_fishing_pole");
        check(helper, FISHING_NETHER, "nether_sturgeon", "magma_jellyfish withered_crucian",
                "quartz_chub fungi_catfish", "flarefin_koi blaze_pike");
        check(helper, FISHING_NETHER_BASALT_DELTAS, "bone_fish", "obsidian_bream", "withered_crucian", "blaze_pike");
        check(helper, FISHING_NETHER_FORESTS, "nether_sturgeon", "magma_jellyfish", "fungi_catfish", "flarefin_koi");
        check(helper, FISHING_NETHER_WASTES, "nether_sturgeon", "magma_jellyfish obsidian_bream", "quartz_chub", "flarefin_koi blaze_pike");
        check(helper, FISHING_NETHER_SOUL_SAND_VALLEY, "bone_fish", "magma_jellyfish", "withered_crucian", "flarefin_koi");
        helper.succeed();
    }

    public static void caves(GameTestHelper helper) {
        check(helper, FISHING_DEEP_DARK, "squid_glow", "specular_snapper", "angler_fish_sculk", "ray_phantom");
        check(helper, FISHING_DRIPSTONE_CAVES, "armored_cod", "dripstone_pufferfish", "cave_trout");
        check(helper, FISHING_ICE_CAVES, "frostspine", "glacial_catfish", "frostfang");
        check(helper, FISHING_LUSH_CAVES, "mud_tuna", "mossy_eel", "ray_bloomtail");
        check(helper, FISHING_SULFUR_CAVES, "bone_fish", "geyser_salmon", "sulfurspine");
        check(helper, FISHING_CAVE_30, "cod", "coal_crucian", "copper_minnow", "iron_bass");
        check(helper, FISHING_CAVE_15, "cod", "coal_crucian", "iron_bass", "crystal_mullet");
        check(helper, FISHING_CAVE_0, "cod", "coal_crucian", "crystal_mullet", "charged_bullhead");
        check(helper, FISHING_CAVE__15, "salmon", "coal_crucian", "charged_bullhead", "amethyst_catfish");
        check(helper, FISHING_CAVE__30, "salmon", "coal_crucian", "charged_bullhead", "emerald_salmon");
        check(helper, FISHING_CAVE__45, "salmon", "coal_crucian", "charged_bullhead", "emerald_salmon diamond_koi");
        var deepest = table(helper, FISHING_CAVE__45);
        var context = params(helper, 0).create(LootContextParamSets.FISHING);
        for (int choice = 0; choice < 2; choice++) {
            var random = new TierRoll(200, 199, choice);
            var result = deepest.getRandomItems(context, random);
            String expected = choice == 0 ? "emerald_salmon" : "diamond_koi";
            helper.assertTrue(random.nestedBound == 2 && result.size() == 1 && name(result.getFirst()).equals(expected),
                    "Expected equal weights in deepest tier 4, choice " + choice + " yielded " + result);
        }
        helper.succeed();
    }

    private static void check(GameTestHelper helper, Identifier id, String... tiers) {
        var loot = table(helper, id);
        var expected = Arrays.stream(tiers).map(t -> Set.of(t.split(" "))).toList();
        for (int luck = -30; luck <= 6; luck++) {
            var context = params(helper, luck).create(LootContextParamSets.FISHING);
            int[] weights = tiers.length == 4
                    ? new int[]{100 - 12 * luck, 60, Math.max(0, 26 + 7 * luck), Math.max(0, 14 + 5 * luck)}
                    : new int[]{100 - 8 * luck, Math.max(0, 68 + 4 * luck), Math.max(0, 32 + 4 * luck)};
            int total = Arrays.stream(weights).sum();
            int start = 0;
            for (int i = 0; i < weights.length; i++) {
                if (weights[i] == 0) continue;
                // Verify both ends of each nonempty interval in the loaded Minecraft table.
                for (int roll : new int[]{start, start + weights[i] - 1}) {
                    var random = new TierRoll(total, roll);
                    var result = loot.getRandomItems(context, random);
                    String at = id + " luck " + luck + " tier " + (i + 1) + " roll " + roll;
                    int bound = weights[i] == total ? 0 : total;
                    helper.assertTrue(random.bound == bound, at + " expected roll bound " + bound + ", got " + random.bound);
                    helper.assertTrue(result.size() == 1 && expected.get(i).contains(name(result.getFirst())),
                            at + " yielded " + result);
                }
                start += weights[i];
            }
        }
    }

    // Minecraft skips nextInt when just one entry has positive weight.
    // Control the tier and optionally its nested selection, leaving item modifiers on the seeded generator.
    private static final class TierRoll extends LegacyRandomSource {
        private final int total;
        private final int roll;
        private final int nestedRoll;
        private int bound;
        private int nestedBound;

        TierRoll(int total, int roll) {
            this(total, roll, -1);
        }

        TierRoll(int total, int roll, int nestedRoll) {
            super(42);
            this.total = total;
            this.roll = roll;
            this.nestedRoll = nestedRoll;
        }

        @Override
        public int nextInt(int limit) {
            if (bound == 0) {
                bound = limit;
                if (limit == total) return roll;
            } else if (nestedRoll >= 0 && nestedBound == 0) {
                nestedBound = limit;
                if (nestedRoll < limit) return nestedRoll;
            }
            return super.nextInt(limit);
        }
    }

}
