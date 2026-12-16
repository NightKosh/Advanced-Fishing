package nightkosh.advanced_fishing.gametest.recipes;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Arrays;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class CraftingTests {

    static void run(GameTestHelper helper) {
        craft(helper, "chum_bucket", "advanced_fishing:chum_bucket", 1, 3,
                "minecraft:rotten_flesh", "minecraft:spider_eye", "minecraft:rotten_flesh", "minecraft:bone", "minecraft:bread", "minecraft:bone", "minecraft:rotten_flesh", "minecraft:bucket", "minecraft:rotten_flesh");
        craft(helper, "crab_pot", "advanced_fishing:crab_pot", 1, 3,
                "minecraft:stick", "minecraft:string", "minecraft:stick", "minecraft:string", "", "minecraft:string", "minecraft:oak_planks", "minecraft:oak_planks", "minecraft:oak_planks");
        craft(helper, "crab_to_brain_coral_block", "minecraft:brain_coral_block", 1, 2,
                "advanced_fishing:coral_crab_brain", "advanced_fishing:coral_crab_brain", "advanced_fishing:coral_crab_brain", "advanced_fishing:coral_crab_brain");
        craft(helper, "crab_to_bubble_coral_block", "minecraft:bubble_coral_block", 1, 2,
                "advanced_fishing:coral_crab_bubble", "advanced_fishing:coral_crab_bubble", "advanced_fishing:coral_crab_bubble", "advanced_fishing:coral_crab_bubble");
        craft(helper, "crab_to_cinnabar", "minecraft:cinnabar", 1, 2,
                "advanced_fishing:vermilion_crab", "advanced_fishing:vermilion_crab", "advanced_fishing:vermilion_crab", "advanced_fishing:vermilion_crab");
        craft(helper, "crab_to_fire_coral_block", "minecraft:fire_coral_block", 1, 2,
                "advanced_fishing:coral_crab_fire", "advanced_fishing:coral_crab_fire", "advanced_fishing:coral_crab_fire", "advanced_fishing:coral_crab_fire");
        craft(helper, "crab_to_horn_coral_block", "minecraft:horn_coral_block", 1, 2,
                "advanced_fishing:coral_crab_horn", "advanced_fishing:coral_crab_horn", "advanced_fishing:coral_crab_horn", "advanced_fishing:coral_crab_horn");
        craft(helper, "crab_to_sulfur", "minecraft:sulfur", 1, 2,
                "advanced_fishing:brimstone_crayfish", "advanced_fishing:brimstone_crayfish", "advanced_fishing:brimstone_crayfish", "advanced_fishing:brimstone_crayfish");
        craft(helper, "crab_to_tube_coral_block", "minecraft:tube_coral_block", 1, 2,
                "advanced_fishing:coral_crab_tube", "advanced_fishing:coral_crab_tube", "advanced_fishing:coral_crab_tube", "advanced_fishing:coral_crab_tube");
        craft(helper, "fish_to_amethyst", "minecraft:amethyst_shard", 1, 1,
                "advanced_fishing:amethyst_catfish");
        craft(helper, "fish_to_blaze_rod", "minecraft:blaze_rod", 1, 1,
                "advanced_fishing:blaze_pike");
        craft(helper, "fish_to_bone", "minecraft:bone", 3, 1,
                "advanced_fishing:bone_fish");
        craft(helper, "fish_to_brown_mushroom", "minecraft:brown_mushroom", 5, 1,
                "advanced_fishing:brown_shroomfin");
        craft(helper, "fish_to_chorus_fruit", "minecraft:popped_chorus_fruit", 4, 1,
                "advanced_fishing:chorus_koi");
        craft(helper, "fish_to_clay", "minecraft:clay_ball", 4, 1,
                "advanced_fishing:mud_tuna");
        craft(helper, "fish_to_coal", "minecraft:coal", 1, 1,
                "advanced_fishing:coal_crucian");
        craft(helper, "fish_to_copper", "minecraft:raw_copper", 1, 1,
                "advanced_fishing:copper_minnow");
        craft(helper, "fish_to_diamond", "minecraft:diamond", 1, 2,
                "advanced_fishing:diamond_koi", "advanced_fishing:diamond_koi");
        craft(helper, "fish_to_emerald", "minecraft:emerald", 1, 1,
                "advanced_fishing:emerald_salmon");
        craft(helper, "fish_to_flint", "minecraft:flint", 2, 1,
                "advanced_fishing:armored_cod");
        craft(helper, "fish_to_pointed_dripstone", "minecraft:pointed_dripstone", 4, 1,
                "advanced_fishing:dripstone_pufferfish");
        craft(helper, "fish_to_sulfur_spike", "minecraft:sulfur_spike", 4, 1,
                "advanced_fishing:sulfurspine");
        craft(helper, "fish_to_icicle", "minecraft:icicle", 4, 1,
                "advanced_fishing:frostspine");
        craft(helper, "fish_to_ice_crystal", "minecraft:ice_crystal", 1, 1,
                "advanced_fishing:glacial_catfish");
        craft(helper, "fish_to_ice_ball", "minecraft:ice_ball", 1, 1,
                "advanced_fishing:frostfang");
        craft(helper, "fish_to_moss_block", "minecraft:moss_block", 1, 1,
                "advanced_fishing:mossy_eel");
        craft(helper, "fish_to_spore_blossom", "minecraft:spore_blossom", 1, 1,
                "advanced_fishing:ray_bloomtail");
        craft(helper, "fish_to_magma_block", "minecraft:magma_block", 1, 2,
                "advanced_fishing:geyser_salmon", "advanced_fishing:geyser_salmon");
        craft(helper, "fish_to_end_stone", "minecraft:end_stone", 1, 1,
                "advanced_fishing:ender_shad");
        craft(helper, "fish_to_ender_pearl", "minecraft:ender_pearl", 1, 1,
                "advanced_fishing:pearl_sardine");
        craft(helper, "fish_to_glowstone_dust", "minecraft:glowstone_dust", 2, 1,
                "advanced_fishing:flarefin_koi");
        craft(helper, "fish_to_gold_ingot", "minecraft:gold_ingot", 1, 1,
                "advanced_fishing:sunfish");
        craft(helper, "fish_to_gunpowder", "minecraft:gunpowder", 3, 1,
                "advanced_fishing:explosive_crucian");
        craft(helper, "fish_to_ice", "minecraft:ice", 1, 1,
                "advanced_fishing:frost_minnow");
        craft(helper, "fish_to_ink_sac", "minecraft:ink_sac", 1, 1,
                "advanced_fishing:squid");
        craft(helper, "fish_to_glow_ink_sac", "minecraft:glow_ink_sac", 1, 1,
                "advanced_fishing:squid_glow");
        craft(helper, "fish_to_sculk", "minecraft:sculk", 2, 1,
                "advanced_fishing:angler_fish_sculk");
        craft(helper, "fish_to_phantom_membrane", "minecraft:phantom_membrane", 1, 1,
                "advanced_fishing:ray_phantom");
        craft(helper, "fish_to_iron", "minecraft:raw_iron", 1, 1,
                "advanced_fishing:iron_bass");
        craft(helper, "fish_to_lava", "minecraft:lava_bucket", 1, 2,
                "advanced_fishing:magma_jellyfish", "minecraft:bucket");
        craft(helper, "fish_to_lazurit", "minecraft:lapis_lazuli", 5, 1,
                "advanced_fishing:crystal_mullet");
        craft(helper, "fish_to_lily_pad", "minecraft:lily_pad", 1, 1,
                "advanced_fishing:ray_swamp");
        craft(helper, "fish_to_magma_cream", "minecraft:magma_cream", 1, 1,
                "advanced_fishing:magma_jellyfish");
        craft(helper, "fish_to_nether_wart", "minecraft:nether_wart", 2, 1,
                "advanced_fishing:fungi_catfish");
        craft(helper, "fish_to_netherrack", "minecraft:netherrack", 1, 1,
                "advanced_fishing:nether_sturgeon");
        craft(helper, "fish_to_obsidian", "minecraft:obsidian", 1, 2,
                "advanced_fishing:obsidian_bream", "advanced_fishing:obsidian_bream");
        craft(helper, "fish_to_packet_ice", "minecraft:packed_ice", 1, 1,
                "advanced_fishing:glacier_anchovy");
        craft(helper, "fish_to_prizmarine_crystal", "minecraft:prismarine_crystals", 2, 1,
                "advanced_fishing:angler_fish");
        craft(helper, "fish_to_prizmarine_shard", "minecraft:prismarine_shard", 4, 1,
                "advanced_fishing:abyssal_lurker");
        craft(helper, "fish_to_quartz", "minecraft:quartz", 4, 1,
                "advanced_fishing:quartz_chub");
        craft(helper, "fish_to_red_mushroom", "minecraft:red_mushroom", 5, 1,
                "advanced_fishing:red_shroomfin");
        craft(helper, "fish_to_redstone", "minecraft:redstone", 5, 1,
                "advanced_fishing:charged_bullhead");
        craft(helper, "fish_to_sand", "minecraft:sand", 1, 1,
                "advanced_fishing:sandy_bass");
        craft(helper, "fish_to_snow", "minecraft:snowball", 4, 1,
                "advanced_fishing:snowy_walleye");
        craft(helper, "fish_to_soul_sand", "minecraft:soul_sand", 1, 1,
                "advanced_fishing:withered_crucian");
        craft(helper, "fish_to_sponge", "minecraft:sponge", 1, 2,
                "advanced_fishing:sponge_eater", "advanced_fishing:sponge_eater");
        craft(helper, "fish_to_water", "minecraft:water_bucket", 1, 2,
                "advanced_fishing:blue_jellyfish", "minecraft:bucket");
        craft(helper, "fishing_dynamite", "advanced_fishing:fishing_dynamite", 2, 1,
                "minecraft:tnt");
        craft(helper, "king_crab_to_calcite", "minecraft:calcite", 1, 2,
                "advanced_fishing:king_crab", "advanced_fishing:king_crab", "advanced_fishing:king_crab", "advanced_fishing:king_crab");
        craft(helper, "snow_crab_to_calcite", "minecraft:calcite", 1, 2,
                "advanced_fishing:snow_crab", "advanced_fishing:snow_crab", "advanced_fishing:snow_crab", "advanced_fishing:snow_crab");
        craft(helper, "spider_crab_to_calcite", "minecraft:calcite", 1, 2,
                "advanced_fishing:spider_crab", "advanced_fishing:spider_crab", "advanced_fishing:spider_crab", "advanced_fishing:spider_crab");
        helper.succeed();
    }

    private static void craft(GameTestHelper helper, String path, String output, int count, int width, String... grid) {
        var items = Arrays.stream(grid).map(id -> id.isEmpty() ? ItemStack.EMPTY : RecipeGameTests.stack(id, 1)).toList();
        var input = CraftingInput.of(width, items.size() / width, items);
        RecipeGameTests.check(helper, RecipeType.CRAFTING, path, input, RecipeGameTests.stack(output, count));
    }

}
