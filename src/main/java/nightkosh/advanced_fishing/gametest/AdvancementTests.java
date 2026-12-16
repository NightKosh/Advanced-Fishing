package nightkosh.advanced_fishing.gametest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import nightkosh.advanced_fishing.api.ModInfo;
import nightkosh.advanced_fishing.core.AFAdvancements;

import java.util.HashSet;
import java.util.Set;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class AdvancementTests {
    private final GameTestHelper helper;
    private final ServerPlayer player;

    private AdvancementTests(GameTestHelper helper) {
        this.helper = helper;
        player = helper.makeMockServerPlayerInLevel();
    }

    static void run(GameTestHelper helper) {
        var test = new AdvancementTests(helper);
        try {
            test.inventory();
            test.crafting();
            test.brewing();
            test.manualAwards();
        } finally {
            helper.getLevel().getServer().getPlayerList().remove(test.player);
        }
        helper.succeed();
    }

    private void inventory() {
        receive(new ItemStack(Items.COD));
        receive("abyssal_lurker", "open_waters", "root");
        receive("amethyst_catfish", "a_strange_crystal", "deep_caverns", "root");
        receive("angelfish", "open_waters", "root");
        receive("angler_fish", "from_the_abyss", "open_waters", "root");
        receive("blaze_pike", "fishing_for_blaze", "root");
        receive("blazing_fishing_pole", "playing_with_fire");
        receive("blue_jellyfish", "open_waters", "root");
        receive("bone_fish", "a_terrible_catch", "root");
        receive("brown_shroomfin", "fungal_shores", "root");
        receive("catfish", "root", "the_local_catch");
        receive("cave_trout", "deep_caverns", "root", "underwater_spelunking");
        receive("charged_bullhead", "deep_caverns", "root");
        receive("chorus_koi", "beyond_the_void", "root", "warped_catch");
        receive("coal_crucian", "deep_caverns", "root");
        receive("copper_minnow", "deep_caverns", "root");
        receive("crystal_mullet", "deep_caverns", "enchanted_catch", "root");
        receive("cursed_koi", "a_terrible_catch", "bad_omen", "root");
        receive("diamond_koi", "deep_caverns", "root", "treasure_of_the_caves");
        receive("emerald_salmon", "deep_caverns", "is_this_tradable", "root");
        receive("armored_cod", "deep_caverns", "root");
        receive("dripstone_pufferfish", "deep_caverns", "root");
        receive("sulfurspine", "deep_caverns", "root", "something_fishy");
        receive("frostspine", "deep_caverns", "root");
        receive("glacial_catfish", "deep_caverns", "root");
        receive("frostfang", "deep_caverns", "root", "deep_freeze");
        receive("mossy_eel", "deep_caverns", "root");
        receive("ray_bloomtail", "deep_caverns", "root", "fish_bouquet");
        receive("geyser_salmon", "deep_caverns", "root");
        receive("ender_shad", "beyond_the_void", "root");
        receive("explosive_crucian", "root", "somethings_hissing", "the_local_catch");
        receive("flarefin_koi", "glow_from_below", "root");
        receive("frost_minnow", "frozen_waters", "root");
        receive("fungi_catfish", "root");
        receive("glacier_anchovy", "frozen_solid", "frozen_waters", "root");
        receive("golden_koi", "desert_catch", "root");
        receive("green_jellyfish", "a_terrible_catch", "root");
        receive("iron_bass", "deep_caverns", "root");
        receive("magma_jellyfish", "root", "too_hot_to_touch");
        receive("mandarinfish", "exotic_catch", "jungle_fishing", "root");
        receive("mud_tuna", "root", "swamp_fisher");
        receive("nether_sturgeon", "root");
        receive("obsidian_bream", "from_fire_to_stone", "root");
        receive("pearl_sardine", "beyond_the_void", "root");
        receive("pike", "root", "the_local_catch");
        receive("piranha", "jungle_fishing", "root");
        receive("quartz_chub", "root");
        receive("red_shroomfin", "fungal_shores", "root");
        receive("ruffe", "root", "swamp_fisher");
        receive("sandy_bass", "desert_catch", "root");
        receive("snowy_walleye", "frozen_waters", "root");
        receive("sparkling_eel", "jungle_fishing", "root");
        receive("specular_snapper", "deep_caverns", "root");
        receive("sponge_eater", "open_waters", "root", "soak_it_up");
        receive("spookyfin", "a_terrible_catch", "root");
        receive("squid", "open_waters", "root");
        receive("squid_glow", "deep_caverns", "root");
        receive("angler_fish_sculk", "deep_caverns", "root");
        receive("ray_phantom", "deep_caverns", "root", "quiet_time");
        receive("sunfish", "desert_catch", "root", "sunken_treasure");
        receive("ray_swamp", "murky_waters", "root", "swamp_fisher");
        receive("withered_crucian", "root");
        var rod = new ItemStack(Items.FISHING_ROD);
        receive(rod.copy());
        rod.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, id("infernal_line"))), 1);
        receive(rod, "infernal_line");
    }

    private void receive(String item, String... expected) {
        receive(new ItemStack(BuiltInRegistries.ITEM.get(id(item)).orElseThrow().value()), expected);
    }

    private void receive(ItemStack stack, String... expected) {
        player.getInventory().setItem(0, stack);
        player.inventoryMenu.broadcastChanges();
        check(stack.toString(), expected);
    }

    private void crafting() {
        receive("crab_pot");
        var level = helper.getLevel();
        var menu = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(level, player.blockPosition()));
        var inputs = menu.getInputGridSlots();
        var ingredients = new net.minecraft.world.item.Item[] {
                Items.STICK, Items.STRING, Items.STICK,
                Items.STRING, Items.AIR, Items.STRING,
                Items.OAK_PLANKS, Items.OAK_PLANKS, Items.OAK_PLANKS
        };
        for (int i = 0; i < ingredients.length; i++) {
            inputs.get(i).set(new ItemStack(ingredients[i]));
        }
        var result = menu.getResultSlot();
        helper.assertTrue(result.hasItem(), "Missing crab pot crafting result");
        result.onTake(player, result.remove(1));
        check("Crafting crab pot", "a_claw_some_idea");
    }

    private void brewing() {
        var slot = new BrewingStandMenu(2, player.getInventory()).getSlot(0);
        slot.onTake(player, PotionContents.createItemStack(Items.POTION, Potions.WATER));
        check("Water bottle");
        slot.onTake(player, PotionContents.createItemStack(Items.POTION, Potions.LUCK));
        check("Luck potion", "liquid_luck");
        slot.onTake(player, new ItemStack(Items.EXPERIENCE_BOTTLE));
        check("Experience bottle", "wisdom_in_a_bottle");
    }

    // Verify the award contract for impossible criteria independently of fishing RNG.
    private void manualAwards() {
        for (String name : Set.of("awakened_rod", "feeding_frenzy", "grim_catch", "is_this_even_legal",
                "luminous_float", "molten_seas", "not_a_fish", "thats_not_water")) {
            AFAdvancements.giveAdvancement(player, helper.getLevel(), id(name));
            check(name, name);
        }
    }

    private void check(String action, String... expected) {
        var actual = new HashSet<String>();
        var progress = player.getAdvancements();
        for (var advancement : helper.getLevel().getServer().getAdvancements().getAllAdvancements()) {
            var key = advancement.id();
            if (key.getNamespace().equals(ModInfo.ID) && advancement.value().display().isPresent()
                    && progress.getOrStartProgress(advancement).isDone()) {
                actual.add(key.getPath());
                for (String criterion : advancement.value().criteria().keySet()) {
                    progress.revoke(advancement, criterion);
                }
            }
        }
        var wanted = Set.of(expected);
        helper.assertTrue(actual.equals(wanted), action + " expected " + wanted + ", got " + actual);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ModInfo.ID, path);
    }

}
