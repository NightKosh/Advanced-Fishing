package nightkosh.advanced_fishing.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import nightkosh.advanced_fishing.core.AFBlockEntities;
import nightkosh.advanced_fishing.gui.CrabPotMenu;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class CrabPotBlockEntity extends BaseContainerBlockEntity {

    public static final int SIZE = 8;
    private static final int CATCH_SECONDS = 30;
    public static final Item BAIT = Items.ROTTEN_FLESH;
    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int seconds;

    public CrabPotBlockEntity(BlockPos pos, BlockState state) {
        super(AFBlockEntities.CRAB_POT_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CrabPotBlockEntity pot) {
        if (level.getGameTime() % 20 == 0 &&
                pot.getItem(0).is(Items.ROTTEN_FLESH) &&
                state.getValue(BlockStateProperties.WATERLOGGED)) {
            pot.seconds++;
            if (pot.seconds >= CATCH_SECONDS &&
                    hasEnoughWater(level, pos)) {
                pot.seconds = 0;
                int output = pot.findOutput();
                if (output >= 0) {
                    pot.removeItem(0, 1);
                    var stack = pot.getItem(output);
                    if (stack.isEmpty()) {
                        //TODO
                        pot.setItem(output, new ItemStack(Items.COD));
                    } else {
                        stack.grow(1);
                    }
                }
            }
            pot.setChanged();
        }
    }

    private static boolean hasEnoughWater(Level level, BlockPos pos) {
        if (level.getFluidState(pos.above()).is(FluidTags.WATER) &&
                level.getFluidState(pos.above(2)).is(FluidTags.WATER)) {
            int water = 0;
            for (var neighbor : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (neighbor.equals(pos) || !level.getFluidState(neighbor).is(FluidTags.WATER)) {
                    continue;
                }
                water++;
                if (water >= 10) {
                    return true;
                }
            }
        }
        return false;
    }

    private int findOutput() {
        for (int i = 1; i < SIZE; i++) {
            var stack = getItem(i);
            //TODO
            if (stack.isEmpty() || (stack.is(Items.COD) && stack.getCount() < stack.getMaxStackSize())) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(BAIT);
    }

    @Override
    public boolean canTakeItem(Container into, int slot, ItemStack stack) {
        return slot != 0;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("CatchSeconds", seconds);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        seconds = input.getIntOr("CatchSeconds", 0);
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("item.advanced_fishing.crab_pot");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new CrabPotMenu(id, inventory, this);
    }

}
