package nightkosh.advanced_fishing.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import nightkosh.advanced_fishing.api.ModInfo;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class AFEnchantments {

    public static final ResourceKey<Enchantment> AWAKENED_ROD =
            ResourceKey.create(Registries.ENCHANTMENT, fromNamespaceAndPath(ModInfo.ID, "awakened_rod"));

    public static final ResourceKey<Enchantment> LUMINOUS_FLOAT =
            ResourceKey.create(Registries.ENCHANTMENT, fromNamespaceAndPath(ModInfo.ID, "luminous_float"));

    public static final ResourceKey<Enchantment> INFERNAL_LINE =
            ResourceKey.create(Registries.ENCHANTMENT, fromNamespaceAndPath(ModInfo.ID, "infernal_line"));

    public static final ResourceKey<Enchantment> CURSE_OF_THE_ABYSS =
            ResourceKey.create(Registries.ENCHANTMENT, fromNamespaceAndPath(ModInfo.ID, "curse_of_the_abyss"));

    public static final ResourceKey<Enchantment> CURSE_OF_FALSE_BITE =
            ResourceKey.create(Registries.ENCHANTMENT, fromNamespaceAndPath(ModInfo.ID, "curse_of_false_bite"));

    public static final ResourceKey<Enchantment> CURSE_OF_SCORCHING_LINE =
            ResourceKey.create(Registries.ENCHANTMENT, fromNamespaceAndPath(ModInfo.ID, "curse_of_scorching_line"));

    public static final ResourceKey<Enchantment> CURSE_OF_MISFORTUNE_OF_THE_SEA =
            ResourceKey.create(Registries.ENCHANTMENT, fromNamespaceAndPath(ModInfo.ID, "curse_of_misfortune_of_the_sea"));

    public static final ResourceKey<Enchantment> CURSE_OF_STILL_WATERS =
            ResourceKey.create(Registries.ENCHANTMENT, fromNamespaceAndPath(ModInfo.ID, "curse_of_still_waters"));

}
