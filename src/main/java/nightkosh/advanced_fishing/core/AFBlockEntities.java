package nightkosh.advanced_fishing.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nightkosh.advanced_fishing.api.ModInfo;
import nightkosh.advanced_fishing.block_entity.CrabPotBlockEntity;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class AFBlockEntities {

    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ModInfo.ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrabPotBlockEntity>> CRAB_POT_ENTITY =
            ENTITIES.register("crab_pot", () -> new BlockEntityType<>(CrabPotBlockEntity::new, AFBlocks.CRAB_POT.get()));

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }

}
