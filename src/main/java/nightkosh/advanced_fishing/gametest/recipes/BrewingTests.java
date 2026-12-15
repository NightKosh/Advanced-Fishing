package nightkosh.advanced_fishing.gametest.recipes;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class BrewingTests {

    static void run(GameTestHelper helper) {
        brew(helper, "experience", "advanced_fishing:mandarinfish", new ItemStack(Items.EXPERIENCE_BOTTLE));
        brew(helper, "luck", "minecraft:tropical_fish", PotionContents.createItemStack(Items.POTION, Potions.LUCK));
        helper.succeed();
    }

    private static void brew(GameTestHelper helper, String name, String reagent, ItemStack expected) {
        var ingredient = RecipeGameTests.stack(reagent, 1);
        var input = new BrewingInput(PotionContents.createItemStack(Items.POTION, Potions.AWKWARD), ingredient);
        var recipe = RecipeGameTests.check(helper, RecipeType.BREWING, "brewing/" + name, input, expected);
        var water = new BrewingInput(PotionContents.createItemStack(Items.POTION, Potions.WATER), ingredient);
        helper.assertTrue(!recipe.matches(water), name + " should require an awkward potion");
    }

}
