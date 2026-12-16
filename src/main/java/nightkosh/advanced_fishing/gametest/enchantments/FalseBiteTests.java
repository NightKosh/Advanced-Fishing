package nightkosh.advanced_fishing.gametest.enchantments;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import nightkosh.advanced_fishing.core.AFEnchantmentHelper;

import static nightkosh.advanced_fishing.core.AFEnchantments.CURSE_OF_FALSE_BITE;
import static nightkosh.advanced_fishing.core.AFEnchantments.CURSE_OF_SCORCHING_LINE;
import static nightkosh.advanced_fishing.core.AFEnchantments.CURSE_OF_THE_ABYSS;
import static nightkosh.advanced_fishing.gametest.enchantments.CurseTestHelper.*;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class FalseBiteTests {

    public static void run(GameTestHelper helper) {
        checkCurse(helper, CURSE_OF_FALSE_BITE, 1);
        for (var hand : InteractionHand.values()) {
            var event = catchFish(helper, hand, CURSE_OF_FALSE_BITE);
            for (int roll = 0; roll < 10; roll++) {
                event.setCanceled(false);
                apply(helper, event, roll, 9);
                helper.assertTrue(event.isCanceled() == (roll < 3), "False Bite in " + hand + ", roll " + roll);
            }
        }
        helper.succeed();
    }

    public static void combined(GameTestHelper helper) {
        var event = catchFish(helper, InteractionHand.MAIN_HAND, CURSE_OF_THE_ABYSS, CURSE_OF_SCORCHING_LINE);
        var offhand = event.getEntity().getOffhandItem();
        offhand.enchant(AFEnchantmentHelper.getEnchantmentHolder(helper.getLevel(), CURSE_OF_FALSE_BITE), 1);
        apply(helper, event, 2, 0);
        helper.assertTrue(event.isCanceled(), "False Bite must cancel the catch");
        helper.assertTrue(!event.getEntity().isOnFire(), "Canceled catch ignited player");
        checkDrowned(helper, event, 0, "Canceled catch");

        event.setCanceled(false);
        apply(helper, event, 3, 0);
        helper.assertTrue(!event.isCanceled(), "False Bite canceled on roll 3");
        helper.assertTrue(event.getEntity().isOnFire(), "Successful catch did not ignite player");
        checkDrowned(helper, event, 1, "Successful catch");
        helper.succeed();
    }

}
