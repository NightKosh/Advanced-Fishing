package nightkosh.advanced_fishing.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nightkosh.advanced_fishing.api.ModInfo;
import nightkosh.advanced_fishing.block.CrabPotBlock;

import java.util.function.Supplier;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class AFBlocks {

    private static final DeferredRegister<Block> BLOCKS_REGISTER = DeferredRegister.create(Registries.BLOCK, ModInfo.ID);

    public static final ResourceKey CRAB_POT_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(ModInfo.ID, "crab_pot"));
    public static final DeferredHolder<Block, CrabPotBlock> CRAB_POT =
            registerBlock("crab_pot", CRAB_POT_RK, CrabPotBlock::new);

    private static <T extends Block> DeferredHolder<Block, T> registerBlock(
            String name, ResourceKey resourceKey, Supplier<T> factory) {
        var block = BLOCKS_REGISTER.register(name, factory);
        AFItems.ITEMS_REGISTER.register(name, () -> new BlockItem(block.get(),
                new Item.Properties()
                        .stacksTo(64)
                        .setId(AFItems.blockIdToItemId(resourceKey))));
        return block;
    }

    public static void register(IEventBus bus) {
        BLOCKS_REGISTER.register(bus);
    }

}
