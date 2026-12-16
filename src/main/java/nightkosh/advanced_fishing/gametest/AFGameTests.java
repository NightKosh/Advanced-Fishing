package nightkosh.advanced_fishing.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import nightkosh.advanced_fishing.api.ModInfo;

import nightkosh.advanced_fishing.gametest.enchantments.AbyssTests;
import nightkosh.advanced_fishing.gametest.enchantments.FalseBiteTests;
import nightkosh.advanced_fishing.gametest.enchantments.MisfortuneTests;
import nightkosh.advanced_fishing.gametest.enchantments.ScorchingLineTests;
import nightkosh.advanced_fishing.gametest.enchantments.StillWatersTests;
import nightkosh.advanced_fishing.gametest.fishing.FishingLootTableTests;
import nightkosh.advanced_fishing.gametest.fishing.FishingLuckTests;
import nightkosh.advanced_fishing.gametest.fishing.LavaFishingTests;
import nightkosh.advanced_fishing.gametest.recipes.RecipeGameTests;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@EventBusSubscriber(modid = ModInfo.ID)
public final class AFGameTests {

    private static final Map<String, Consumer<GameTestHelper>> TESTS = testsMap();

    private static Map<String, Consumer<GameTestHelper>> testsMap() {
        var tests = new HashMap<>(RecipeGameTests.TESTS);
        tests.put("advancements", AdvancementTests::run);
        tests.put("cave_fishing", CaveFishingTests::run);
        tests.put("fishing_luck", FishingLuckTests::run);
        tests.put("fishing_tier_weights", FishingLootTableTests::tiers);
        tests.put("fishing_cave_weights", FishingLootTableTests::caves);
        tests.put("water_fishing", WaterFishingTests::biomes);
        tests.put("fishing_fallback", WaterFishingTests::fallback);
        tests.put("lava_fishing", LavaFishingTests::biomes);
        tests.put("lava_treasure", LavaFishingTests::overworldTreasure);
        tests.put("nether_treasure", LavaFishingTests::netherTreasure);
        tests.put("resources", ResourceIntegrityTests::run);
        tests.put("nether_fortress_loot", NetherFortressLootTests::run);
        tests.put("chum_bucket_uses", ChumTests::bucketUses);
        tests.put("chum_water", ChumTests::water);
        tests.put("chum_dry_and_lava", ChumTests::dryAndLava);
        tests.put("chum_lifetime", ChumTests::lifetime);
        tests.put("chum_bonus", ChumTests::bonus);
        tests.put("chum_range", ChumTests::range);
        tests.put("chum_advancement", ChumTests::advancement);
        tests.put("fishing_dynamite_water", FishingDynamiteTests::water);
        tests.put("fishing_dynamite_flowing_water", FishingDynamiteTests::flowingWater);
        tests.put("fishing_dynamite_lava", FishingDynamiteTests::lava);
        tests.put("fishing_dynamite_block", FishingDynamiteTests::block);
        tests.put("fishing_dynamite_entity", FishingDynamiteTests::entity);
        tests.put("fishing_dynamite_advancement", FishingDynamiteTests::advancement);
        tests.put("crab_pot_on_hopper", CrabPotTests::placeOnHopper);
        tests.put("crab_pot_drops", CrabPotTests::drops);
        tests.put("crab_pot_water", CrabPotTests::water);
        tests.put("crab_pot_bait", CrabPotTests::bait);
        tests.put("crab_pot_catch", CrabPotTests::catchAndJunk);
        tests.put("crab_pot_storage", CrabPotTests::storage);
        tests.put("crab_pot_save_load", CrabPotTests::saveLoad);
        tests.put("crab_pot_menu", CrabPotTests::menu);
        tests.put("crab_pot_biomes", CrabPotTests::biomes);
        tests.put("still_waters", StillWatersTests::run);
        tests.put("misfortune", MisfortuneTests::run);
        tests.put("false_bite", FalseBiteTests::run);
        tests.put("curse_of_the_abyss", AbyssTests::run);
        tests.put("scorching_line", ScorchingLineTests::run);
        tests.put("combined_fishing_curses", FalseBiteTests::combined);
        return Map.copyOf(tests);
    }

    @SubscribeEvent
    public static void functions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> TESTS.forEach((name, test) ->
                registry.register(Identifier.fromNamespaceAndPath(ModInfo.ID, name), test)));
    }

    @SubscribeEvent
    public static void tests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(Identifier.fromNamespaceAndPath(ModInfo.ID, "advanced_fishing"));
        var data = new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 20, 0, true);
        for (String name : TESTS.keySet()) {
            var id = Identifier.fromNamespaceAndPath(ModInfo.ID, name);
            event.registerTest(id, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id), data));
        }
    }

}
