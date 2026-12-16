package nightkosh.advanced_fishing.gametest.enchantments;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;

import static nightkosh.advanced_fishing.core.AFEnchantments.CURSE_OF_THE_ABYSS;
import static nightkosh.advanced_fishing.gametest.enchantments.CurseTestHelper.*;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class AbyssTests {

    public static void run(GameTestHelper helper) {
        checkCurse(helper, CURSE_OF_THE_ABYSS, 1);
        for (var hand : InteractionHand.values()) {
            var event = catchFish(helper, hand, CURSE_OF_THE_ABYSS);
            for (int roll = 0; roll < 10; roll++) {
                apply(helper, event, 9, roll);
                helper.assertTrue(!event.isCanceled(), "Abyss canceled the catch");
                checkDrowned(helper, event, roll < 2 ? 1 : 0, "Abyss in " + hand + ", roll " + roll);
            }
        }
        helper.succeed();
    }

}
