package nightkosh.advanced_fishing.gui;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class CrabPotInventorySlot extends Slot {

    public CrabPotInventorySlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y, Section.CONTAINER);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

}
