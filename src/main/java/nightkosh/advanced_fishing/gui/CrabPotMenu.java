package nightkosh.advanced_fishing.gui;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import nightkosh.advanced_fishing.core.AFMenus;

import static nightkosh.advanced_fishing.block_entity.CrabPotBlockEntity.SIZE;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class CrabPotMenu extends AbstractContainerMenu {

    private final Container pot;

    public CrabPotMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(SIZE));
    }

    public CrabPotMenu(int id, Inventory inventory, Container pot) {
        super(AFMenus.CRAB_POT_MENU.get(), id);
        this.pot = pot;
        addSlot(new CrabPotSlot(pot, 0, 8, 18));
        for (int i = 1; i < SIZE; i++) {
            addSlot(new CrabPotInventorySlot(pot, i, 26 + i * 18, 18));
        }
        addStandardInventorySlots(inventory, 8, 49);
    }

    @Override
    public boolean stillValid(Player player) {
        return pot.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        var slot = slots.get(index);
        var stack = slot.getItem();
        if (!stack.isEmpty()) {
            var original = stack.copy();
            boolean moved = index < SIZE ?
                    moveItemStackTo(stack, SIZE, slots.size(), true) :
                    stack.is(Items.ROTTEN_FLESH) && moveItemStackTo(stack, 0, 1, false);
            if (moved) {
                if (stack.isEmpty()) {
                    slot.setByPlayer(ItemStack.EMPTY);
                } else {
                    slot.setChanged();
                }
                slot.onTake(player, stack);
                return original;
            }
        }
        return ItemStack.EMPTY;
    }

}
