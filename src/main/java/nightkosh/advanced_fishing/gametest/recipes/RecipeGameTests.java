package nightkosh.advanced_fishing.gametest.recipes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import nightkosh.advanced_fishing.api.ModInfo;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class RecipeGameTests {

    public static final Map<String, Consumer<GameTestHelper>> TESTS = Map.of(
            "smelting", SmeltingTests::run,
            "smoking", SmokingTests::run,
            "campfire", CampfireTests::run,
            "brewing", BrewingTests::run,
            "crafting", CraftingTests::run);

    static ItemStack stack(String id, int count) {
        var item = BuiltInRegistries.ITEM.get(Identifier.parse(id)).orElseThrow();
        return new ItemStack(item.value(), count);
    }

    static <I extends RecipeInput, R extends Recipe<I>> R check(GameTestHelper helper, RecipeType<R> type,
            String path, I input, ItemStack expected) {
        var level = helper.getLevel();
        var id = Identifier.fromNamespaceAndPath(ModInfo.ID, path);
        var match = level.recipeAccess().getRecipeFor(type, input, level)
                .orElseThrow(() -> new IllegalStateException("No matching recipe for " + id));
        helper.assertTrue(match.id().identifier().equals(id), id + ": matched " + match.id().identifier());
        var actual = match.value().assemble(input);
        helper.assertTrue(ItemStack.matches(actual, expected), id + ": expected " + expected + ", got " + actual);
        return match.value();
    }

    // All three cooking methods share the same inputs and yields.
    static void cooking(GameTestHelper helper, RecipeType<? extends AbstractCookingRecipe> type, String folder, int ticks) {
        record Dish(String raw, String cooked, int count) {}
        var dishes = new Dish[] {
                new Dish("advanced_fishing:abyssal_lurker", "advanced_fishing:cooked_eel", 1),
                new Dish("advanced_fishing:amethyst_catfish", "advanced_fishing:cooked_catfish", 1),
                new Dish("advanced_fishing:angelfish", "minecraft:cooked_cod", 2),
                new Dish("advanced_fishing:angler_fish", "advanced_fishing:cooked_angler_fish", 1),
                new Dish("advanced_fishing:angler_fish_sculk", "advanced_fishing:cooked_angler_fish", 1),
                new Dish("advanced_fishing:armored_cod", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:blaze_pike", "advanced_fishing:cooked_pike", 1),
                new Dish("advanced_fishing:blue_crayfish", "advanced_fishing:cooked_crayfish", 2),
                new Dish("advanced_fishing:blue_jellyfish", "advanced_fishing:cooked_jellyfish", 1),
                new Dish("advanced_fishing:brimstone_crayfish", "advanced_fishing:cooked_crayfish", 1),
                new Dish("advanced_fishing:brown_shroomfin", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:catfish", "advanced_fishing:cooked_catfish", 1),
                new Dish("advanced_fishing:cave_trout", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:charged_bullhead", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:chorus_koi", "advanced_fishing:cooked_koi", 1),
                new Dish("advanced_fishing:coal_crucian", "advanced_fishing:cooked_crucian", 1),
                new Dish("advanced_fishing:copper_minnow", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:coral_crab_brain", "advanced_fishing:cooked_crab", 1),
                new Dish("advanced_fishing:coral_crab_bubble", "advanced_fishing:cooked_crab", 1),
                new Dish("advanced_fishing:coral_crab_fire", "advanced_fishing:cooked_crab", 1),
                new Dish("advanced_fishing:coral_crab_horn", "advanced_fishing:cooked_crab", 1),
                new Dish("advanced_fishing:coral_crab_tube", "advanced_fishing:cooked_crab", 1),
                new Dish("advanced_fishing:crayfish", "advanced_fishing:cooked_crayfish", 1),
                new Dish("advanced_fishing:crystal_mullet", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:cursed_koi", "advanced_fishing:cooked_koi", 1),
                new Dish("advanced_fishing:diamond_koi", "advanced_fishing:cooked_koi", 1),
                new Dish("advanced_fishing:dripstone_pufferfish", "advanced_fishing:cooked_pufferfish", 1),
                new Dish("advanced_fishing:sulfurspine", "advanced_fishing:cooked_pufferfish", 1),
                new Dish("advanced_fishing:frostspine", "advanced_fishing:cooked_pufferfish", 1),
                new Dish("advanced_fishing:glacial_catfish", "advanced_fishing:cooked_catfish", 1),
                new Dish("advanced_fishing:frostfang", "advanced_fishing:cooked_pike", 1),
                new Dish("advanced_fishing:mossy_eel", "advanced_fishing:cooked_eel", 1),
                new Dish("advanced_fishing:ray_bloomtail", "advanced_fishing:cooked_ray", 1),
                new Dish("advanced_fishing:emerald_salmon", "minecraft:cooked_salmon", 1),
                new Dish("advanced_fishing:geyser_salmon", "minecraft:cooked_salmon", 1),
                new Dish("advanced_fishing:ender_shad", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:explosive_crucian", "advanced_fishing:cooked_crucian", 1),
                new Dish("advanced_fishing:flarefin_koi", "advanced_fishing:cooked_koi", 1),
                new Dish("advanced_fishing:frost_minnow", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:fungi_catfish", "advanced_fishing:cooked_catfish", 1),
                new Dish("advanced_fishing:glacier_anchovy", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:golden_koi", "advanced_fishing:cooked_koi", 1),
                new Dish("advanced_fishing:green_jellyfish", "advanced_fishing:cooked_jellyfish", 1),
                new Dish("advanced_fishing:iron_bass", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:king_crab", "advanced_fishing:cooked_crab", 3),
                new Dish("advanced_fishing:lobster", "advanced_fishing:cooked_crayfish", 2),
                new Dish("advanced_fishing:magma_jellyfish", "advanced_fishing:cooked_jellyfish", 1),
                new Dish("advanced_fishing:mandarinfish", "minecraft:cooked_cod", 2),
                new Dish("advanced_fishing:mud_tuna", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:nether_sturgeon", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:obsidian_bream", "minecraft:cooked_cod", 2),
                new Dish("advanced_fishing:pearl_sardine", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:pike", "advanced_fishing:cooked_pike", 1),
                new Dish("advanced_fishing:piranha", "minecraft:cooked_cod", 1),
                new Dish("minecraft:pufferfish", "advanced_fishing:cooked_pufferfish", 1),
                new Dish("advanced_fishing:quartz_chub", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:red_shroomfin", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:ruffe", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:sandy_bass", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:shrimp", "advanced_fishing:cooked_shrimp", 1),
                new Dish("advanced_fishing:snow_crab", "advanced_fishing:cooked_crab", 1),
                new Dish("advanced_fishing:snowy_walleye", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:sparkling_eel", "advanced_fishing:cooked_eel", 1),
                new Dish("advanced_fishing:specular_snapper", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:spider_crab", "advanced_fishing:cooked_crab", 2),
                new Dish("advanced_fishing:sponge_eater", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:squid", "advanced_fishing:cooked_squid", 1),
                new Dish("advanced_fishing:squid_glow", "advanced_fishing:cooked_squid", 1),
                new Dish("advanced_fishing:sunfish", "minecraft:cooked_cod", 2),
                new Dish("advanced_fishing:ray_phantom", "advanced_fishing:cooked_ray", 1),
                new Dish("advanced_fishing:ray_swamp", "advanced_fishing:cooked_ray", 1),
                new Dish("minecraft:tropical_fish", "minecraft:cooked_cod", 1),
                new Dish("advanced_fishing:vermilion_crab", "advanced_fishing:cooked_crab", 1),
                new Dish("advanced_fishing:withered_crucian", "advanced_fishing:cooked_crucian", 1),
        };
        for (var dish : dishes) {
            var path = folder + "/cooked_" + Identifier.parse(dish.raw()).getPath();
            var recipe = check(helper, type, path, new SingleRecipeInput(stack(dish.raw(), 1)),
                    stack(dish.cooked(), dish.count()));
            helper.assertTrue(recipe.cookingTime() == ticks, path + ": cooking time " + recipe.cookingTime());
            helper.assertTrue(recipe.experience() == 0.35F, path + ": experience " + recipe.experience());
        }
        helper.succeed();
    }

}
