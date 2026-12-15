package nightkosh.advanced_fishing.gametest.recipes;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class CampfireTests {

    static void run(GameTestHelper helper) {
        RecipeGameTests.cooking(helper, RecipeType.CAMPFIRE_COOKING, "campfire", 600);
    }

}
