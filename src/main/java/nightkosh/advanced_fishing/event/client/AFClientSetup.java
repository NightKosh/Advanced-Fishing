package nightkosh.advanced_fishing.event.client;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import nightkosh.advanced_fishing.gui.CrabPotMenu;
import nightkosh.advanced_fishing.core.AFMenus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import nightkosh.advanced_fishing.api.ModInfo;
import nightkosh.advanced_fishing.core.AFEntities;
import nightkosh.advanced_fishing.entity.Chum;
import nightkosh.advanced_fishing.entity.projectile.ChumBucket;
import nightkosh.advanced_fishing.entity.projectile.FishingDynamite;
import nightkosh.advanced_fishing.gui.CrabPotScreen;
import nightkosh.advanced_fishing.renderer.AFFishingHookRenderer;
import nightkosh.advanced_fishing.renderer.ChumRenderer;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT)
public class AFClientSetup {

    @SubscribeEvent
    public static void entityRenderers(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper -> helper.register(
                AFMenus.CRAB_POT_MENU.getId(),
                (MenuScreens.ScreenConstructor<CrabPotMenu, CrabPotScreen>) CrabPotScreen::new));
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
            helper.register(
                    AFEntities.getCustomFishHook().builtInRegistryHolder().key().identifier(),
                    (EntityRendererProvider<FishingHook>) AFFishingHookRenderer::new
            );
            helper.register(
                    AFEntities.getLavaFishHook().builtInRegistryHolder().key().identifier(),
                    (EntityRendererProvider<FishingHook>) AFFishingHookRenderer::new
            );
            helper.register(
                    AFEntities.getFireproofItem().builtInRegistryHolder().key().identifier(),
                    (EntityRendererProvider<ItemEntity>) ItemEntityRenderer::new
            );
            helper.register(
                    AFEntities.CHUM.getId(),
                    (EntityRendererProvider<Chum>) ChumRenderer::new
            );
            helper.register(
                    AFEntities.CHUM_BUCKET.getId(),
                    (EntityRendererProvider<ChumBucket>) ThrownItemRenderer::new
            );
            helper.register(AFEntities.FISHING_DYNAMITE.getId(),
                    (EntityRendererProvider<FishingDynamite>) ThrownItemRenderer::new);
        });
    }

}
