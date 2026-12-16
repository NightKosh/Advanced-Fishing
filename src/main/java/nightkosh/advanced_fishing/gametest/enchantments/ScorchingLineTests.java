package nightkosh.advanced_fishing.gametest.enchantments;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.common.NeoForge;

import static nightkosh.advanced_fishing.core.AFEnchantments.CURSE_OF_SCORCHING_LINE;
import static nightkosh.advanced_fishing.gametest.enchantments.CurseTestHelper.*;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class ScorchingLineTests {

    public static void run(GameTestHelper helper) {
        checkCurse(helper, CURSE_OF_SCORCHING_LINE, 1);
        var plain = catchFish(helper, InteractionHand.MAIN_HAND);
        apply(helper, plain, 0, 0);
        helper.assertTrue(!plain.isCanceled() && !plain.getEntity().isOnFire(), "Unenchanted rod triggered a curse");
        checkDrowned(helper, plain, 0, "Unenchanted rod");
        for (var hand : InteractionHand.values()) {
            var event = catchFish(helper, hand, CURSE_OF_SCORCHING_LINE);
            NeoForge.EVENT_BUS.post(event);
            helper.assertTrue(!event.isCanceled(), "Scorching Line canceled the catch");
            helper.assertTrue(event.getEntity().getRemainingFireTicks() == 100, "Expected 5 seconds of fire in " + hand);
        }
        helper.succeed();
    }

}
