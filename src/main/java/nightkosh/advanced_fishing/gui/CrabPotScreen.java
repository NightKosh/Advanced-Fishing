package nightkosh.advanced_fishing.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class CrabPotScreen extends AbstractContainerScreen<CrabPotMenu> {

    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    public CrabPotScreen(CrabPotMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 132);
        inventoryLabelY = 38;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = leftPos;
        int y = topPos;
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, x, y, 0, 0, 176, 35, 256, 256);
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, x, y + 35, 0, 126, 176, 96, 256, 256);
        // Replace the second chest slot with an arrow between bait and catch.
        graphics.fill(x + 25, y + 17, x + 43, y + 35, 0xFFC6C6C6);
        graphics.fill(x + 28, y + 25, x + 36, y + 27, 0xFF555555);
        for (int i = 0; i < 5; i++) {
            graphics.fill(x + 35 + i, y + 21 + i, x + 36 + i, y + 31 - i, 0xFF555555);
        }
    }

}
