package nightkosh.advanced_fishing.gametest.fishing;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import nightkosh.advanced_fishing.core.CatchManager;
import nightkosh.advanced_fishing.core.CatchManager.WaterCatchType;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class FishingLuckTests {

    public static void run(GameTestHelper helper) {
        for (int luck = -30; luck <= 6; luck++) {
            int junk = Math.clamp(20 - 5 * luck, 0, 70);
            int treasure = Math.max(0, 3 + luck);
            for (int roll = 0; roll < 100; roll++) {
                boolean rare = roll >= 100 - treasure;
                var noJunk = rare ? WaterCatchType.TREASURE : WaterCatchType.FISH;
                var expected = roll < junk ? WaterCatchType.JUNK : noJunk;
                String at = " at luck " + luck + ", roll " + roll;
                helper.assertTrue(CatchManager.getWaterCatchType(roll, luck, true) == expected, "Expected " + expected + at);
                helper.assertTrue(CatchManager.getWaterCatchType(roll, luck, false) == noJunk, "Wrong no-junk result" + at);
                helper.assertTrue(CatchManager.isNetherTreasure(new Roll(roll), luck) == rare, "Wrong Nether treasure" + at);
            }
        }
        helper.succeed();
    }

    static final class Roll extends LegacyRandomSource {
        private final int value;

        Roll(int value) {
            super(0);
            this.value = value;
        }

        @Override
        public int nextInt(int bound) {
            if (bound != 100) throw new AssertionError("Expected a percentage roll, got bound " + bound);
            return value;
        }
    }

}
