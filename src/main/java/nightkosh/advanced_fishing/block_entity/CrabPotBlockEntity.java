package nightkosh.advanced_fishing.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import nightkosh.advanced_fishing.core.AFBlockEntities;
import nightkosh.advanced_fishing.core.AFBlocks;
import nightkosh.advanced_fishing.core.CatchManager;
import nightkosh.advanced_fishing.core.AFTLootTables;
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
    private static final int JUNK_CHANCE_PERCENT = 25;
    public static final Item BAIT = Items.ROTTEN_FLESH;
    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int seconds;

    public CrabPotBlockEntity(BlockPos pos, BlockState state) {
        super(AFBlockEntities.CRAB_POT_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CrabPotBlockEntity pot) {
        if (level instanceof ServerLevel serverLevel) {
            pot.tick(serverLevel, level.getGameTime(), level.getRandom());
        }
    }

    public void tick(ServerLevel level, long gameTime, RandomSource random) {
        if (gameTime % 20 == 0 &&
                getItem(0).is(BAIT) &&
                getBlockState().getValue(BlockStateProperties.WATERLOGGED)) {
            seconds++;
            if (seconds >= CATCH_SECONDS && hasEnoughWater(level, getBlockPos())) {
                seconds = 0;
                tryCatch(level, getBlockPos(), random);
            }
            setChanged();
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

    private void tryCatch(ServerLevel level, BlockPos pos, RandomSource random) {
        boolean junk = random.nextInt(100) < JUNK_CHANCE_PERCENT;
        var table = junk ?
                AFTLootTables.CRAB_POT_JUNK :
                CatchManager.getCrabPotTable(level.getBiome(pos));
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, new ItemStack(AFBlocks.CRAB_POT.get()));
        var catches = CatchManager.getCatch(params, level, table);
        if (!catches.isEmpty()) {
            var caught = catches.getFirst();
            if (!caught.isEmpty() && caught.getCount() <= getMaxStackSize(caught)) {
                int output = findOutput(caught);
                if (output >= 0) {
                    var stack = getItem(output);
                    if (stack.isEmpty()) {
                        setItem(output, caught);
                    } else {
                        stack.grow(caught.getCount());
                    }
                    if (!junk) {
                        removeItem(0, 1);
                    }
                }
            }
        }
    }

    private int findOutput(ItemStack caught) {
        int empty = -1;
        for (int i = 1; i < SIZE; i++) {
            var stack = getItem(i);
            if (stack.isEmpty()) {
                if (empty < 0) {
                    empty = i;
                }
            } else if (ItemStack.isSameItemSameComponents(stack, caught) &&
                    stack.getCount() + caught.getCount() <= getMaxStackSize(stack)) {
                return i;
            }
        }
        return empty;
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
