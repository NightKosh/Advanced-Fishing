package nightkosh.advanced_fishing.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import nightkosh.advanced_fishing.core.AFBlocks;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class CrabPotTests {

    static void placeOnHopper(GameTestHelper helper) {
        var hopper = BlockPos.ZERO;
        var pos = hopper.above();
        var pot = AFBlocks.CRAB_POT.get();
        helper.setBlock(hopper, Blocks.HOPPER);
        helper.setBlock(pos, Blocks.WATER);
        helper.placeBlock(pos, pot, Direction.NORTH);
        helper.assertBlockPresent(pot, pos);
        helper.assertTrue(helper.getBlockState(pos).getValue(BlockStateProperties.WATERLOGGED),
                "The crab pot should remain waterlogged");

        helper.setBlock(hopper, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.ENABLED, false));
        helper.assertBlockPresent(pot, pos);
        helper.setBlock(hopper, Blocks.AIR);
        helper.assertBlockNotPresent(pot, pos);
        helper.succeed();
    }
    
}
