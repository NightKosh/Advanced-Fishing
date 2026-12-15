package nightkosh.advanced_fishing.gametest.recipes;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class SmeltingTests {

    static void run(GameTestHelper helper) {
        RecipeGameTests.cooking(helper, RecipeType.SMELTING, "smelting", 200);
    }

}
