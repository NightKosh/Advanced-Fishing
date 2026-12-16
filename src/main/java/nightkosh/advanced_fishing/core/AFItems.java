package nightkosh.advanced_fishing.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nightkosh.advanced_fishing.api.EnumFishType;
import nightkosh.advanced_fishing.api.ModInfo;
import nightkosh.advanced_fishing.item.ChumBucketItem;
import nightkosh.advanced_fishing.item.FishingDynamiteItem;
import nightkosh.advanced_fishing.item.ItemBlazingFishingRod;
import nightkosh.advanced_fishing.item.ItemFish;

import java.util.HashMap;
import java.util.Map;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class AFItems {

    public static final DeferredRegister<Item> ITEMS_REGISTER =
            DeferredRegister.create(Registries.ITEM, ModInfo.ID);

    private static final DeferredHolder<Item, ItemBlazingFishingRod> BLAZING_FISHING_POLE =
            ITEMS_REGISTER.register("blazing_fishing_pole", ItemBlazingFishingRod::new);

    public static final DeferredHolder<Item, ChumBucketItem> CHUM_BUCKET =
            ITEMS_REGISTER.register("chum_bucket", ChumBucketItem::new);

    public static final DeferredHolder<Item, FishingDynamiteItem> FISHING_DYNAMITE =
            ITEMS_REGISTER.register("fishing_dynamite", FishingDynamiteItem::new);

    // fish
    private static final Map<EnumFishType, DeferredHolder<Item, ItemFish>> FISHES = new HashMap<>();

    static {
        for (var fishType : EnumFishType.values()) {
            FISHES.put(fishType, ITEMS_REGISTER.register(fishType.getName(), () -> new ItemFish(fishType, new Item.Properties()
                    .stacksTo(64)
                    .rarity(fishType.getRarity())
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, fishType.getName())))
                    .food(new FoodProperties.Builder()
                            .nutrition(fishType.getHealAmount())
                            .saturationModifier(fishType.getSaturationModifier())
                            .build()))));
        }
    }

    // cooked fish
    public static final DeferredHolder<Item, Item> COOKED_PUFFERFISH =
            ITEMS_REGISTER.register("cooked_pufferfish", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_pufferfish")))
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.8F)//6.4
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_PIKE =
            ITEMS_REGISTER.register("cooked_pike", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_pike")))
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.7F)//11.2
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_CATFISH =
            ITEMS_REGISTER.register("cooked_catfish", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_catfish")))
                    .food(new FoodProperties.Builder()
                            .nutrition(15)
                            .saturationModifier(0.2F)//6
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_CRUCIAN =
            ITEMS_REGISTER.register("cooked_crucian", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_crucian")))
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.8F)//12.8
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_EEL =
            ITEMS_REGISTER.register("cooked_eel", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_eel")))
                    .food(new FoodProperties.Builder()
                            .nutrition(5)
                            .saturationModifier(0.9F)//9
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_KOI =
            ITEMS_REGISTER.register("cooked_koi", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_koi")))
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(2F)//16
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_RAY =
            ITEMS_REGISTER.register("cooked_ray", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_ray")))
                    .food(new FoodProperties.Builder()
                            .nutrition(7)
                            .saturationModifier(0.8F)//11.2
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_ANGLER_FISH =
            ITEMS_REGISTER.register("cooked_angler_fish", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_angler_fish")))
                    .food(new FoodProperties.Builder()
                            .nutrition(12)
                            .saturationModifier(0.5F)//12
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_SQUID =
            ITEMS_REGISTER.register("cooked_squid", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_squid")))
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.5F)//4
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_JELLYFISH =
            ITEMS_REGISTER.register("cooked_jellyfish", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_jellyfish")))
                    .food(new FoodProperties.Builder()
                            .nutrition(3)
                            .saturationModifier(0.8F)//4.8
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_CRAYFISH =
            ITEMS_REGISTER.register("cooked_crayfish", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_crayfish")))
                    .food(new FoodProperties.Builder()
                            .nutrition(3)
                            .saturationModifier(0.6F)//3.6
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_SHRIMP =
            ITEMS_REGISTER.register("cooked_shrimp", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_shrimp")))
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.6F)//2.4
                            .build())));

    public static final DeferredHolder<Item, Item> COOKED_CRAB =
            ITEMS_REGISTER.register("cooked_crab", () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "cooked_crab")))
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.7F)//5.6
                            .build())));

    public static void register(IEventBus eventBus) {
        ITEMS_REGISTER.register(eventBus);
    }

    public static Item getFish(EnumFishType fishType) {
        return FISHES.get(fishType).get();
    }

    public static Item getBlazingFishingPole() {
        return BLAZING_FISHING_POLE.get();
    }

    public static ResourceKey<Item> blockIdToItemId(ResourceKey<Block> blockName) {
        return ResourceKey.create(Registries.ITEM, blockName.identifier());
    }

}
