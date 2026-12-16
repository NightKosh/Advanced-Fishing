package nightkosh.advanced_fishing.api;

import net.minecraft.world.item.Rarity;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public enum EnumFishType {
    PIKE("pike", 2, 0.2F),
    CATFISH("catfish", 3, 0.2F, Rarity.UNCOMMON),
    EXPLOSIVE_CRUCIAN("explosive_crucian", 1, Rarity.RARE),

    RED_SHROOMFIN("red_shroomfin", 2, Rarity.RARE),
    BROWN_SHROOMFIN("brown_shroomfin", 2, Rarity.RARE),

    RUFFE("ruffe", 2),
    MUD_TUNA("mud_tuna", 2, Rarity.UNCOMMON),
    SWAMP_RAY("ray_swamp", 1, Rarity.RARE),

    PIRANHA("piranha", 2),
    SPARKLING_EEL("sparkling_eel", 2, Rarity.UNCOMMON),
    MANDARINFISH("mandarinfish", 3, Rarity.RARE),

    SANDY_BASS("sandy_bass", 1),
    GOLDEN_KOI("golden_koi", 2, Rarity.UNCOMMON),
    SUNFISH("sunfish", 2, Rarity.RARE),

    SNOWY_WALLEYE("snowy_walleye", 2),
    FROST_MINNOW("frost_minnow", 2, Rarity.UNCOMMON),
    GLACIER_ANCHOVY("glacier_anchovy", 1, Rarity.RARE),

    SQUID("squid", 1),
    ANGELFISH("angelfish", 2),
    BLUE_JELLYFISH("blue_jellyfish", 1),
    ABYSSAL_LURKER("abyssal_lurker", 1, Rarity.UNCOMMON),
    SPONGE_EATER("sponge_eater", 2, Rarity.RARE),
    ANGLER_FISH("angler_fish", 2, Rarity.RARE),

    COAL_CRUCIAN("coal_crucian", 1),
    COPPER_MINNOW("copper_minnow", 1),
    IRON_BASS("iron_bass", 1),
    CRYSTAL_MULLET("crystal_mullet", 1, Rarity.UNCOMMON),
    CHARGED_BULLHEAD("charged_bullhead", 1, Rarity.UNCOMMON),
    AMETHYST_CATFISH("amethyst_catfish", 1, Rarity.RARE),
    EMERALD_SALMON("emerald_salmon", 1, Rarity.RARE),
    DIAMOND_KOI("diamond_koi", 1, Rarity.EPIC),

    NETHER_STURGEON("nether_sturgeon", 1),
    MAGMA_JELLYFISH("magma_jellyfish", 1),
    OBSIDIAN_BREAM("obsidian_bream", 1),
    WITHERED_CRUCIAN("withered_crucian", 1, Rarity.UNCOMMON),
    QUARTZ_CHUB("quartz_chub", 1, Rarity.UNCOMMON),
    FUNGI_CATFISH("fungi_catfish", 1, Rarity.UNCOMMON),
    FLAREFIN_KOI("flarefin_koi", 1, Rarity.RARE),
    BLAZE_PIKE("blaze_pike", 1, Rarity.RARE),

    ENDER_SHAD("ender_shad", 1),
    PEARL_SARDINE("pearl_sardine", 2, Rarity.UNCOMMON),
    CHORUS_KOI("chorus_koi", 2, Rarity.RARE),

    GREEN_JELLYFISH("green_jellyfish", 1, Rarity.UNCOMMON),
    BONE_FISH("bone_fish", 1, 0.05F, Rarity.UNCOMMON),
    SPOOKYFIN("spookyfin", 1, Rarity.UNCOMMON),
    CURSED_KOI("cursed_koi", 1, Rarity.RARE),

    GLOW_SQUID("squid_glow", 1),
    SPECULAR_SNAPPER("specular_snapper", 2, Rarity.UNCOMMON),
    SCULK_ANGLER_FISH("angler_fish_sculk", 1, Rarity.RARE),
    RAY_PHANTOM("ray_phantom", 1, Rarity.RARE),

    MOSSY_EEL("mossy_eel", 2, Rarity.UNCOMMON),
    RAY_BLOOMTAIL("ray_bloomtail", 1, Rarity.RARE),

    FROSTSPINE("frostspine", 1),
    GLACIAL_CATFISH("glacial_catfish", 1, Rarity.UNCOMMON),
    FROSTFANG("frostfang", 1, Rarity.RARE),

    GEYSER_SALMON("geyser_salmon", 1, Rarity.UNCOMMON),
    SULFURSPINE("sulfurspine", 1, Rarity.RARE),

    ARMORED_COD("armored_cod", 1),
    DRIPSTONE_PUFFERFISH("dripstone_pufferfish", 1, Rarity.UNCOMMON),
    CAVE_TROUT("cave_trout", 2, Rarity.RARE),

    MAGIKARP("magikarp", 1, 0.05F, Rarity.EPIC),

    CRAYFISH("crayfish", 1, 0.05F),
    BLUE_CRAYFISH("blue_crayfish", 1, 0.05F, Rarity.UNCOMMON),
    BRIMSTONE_CRAYFISH("brimstone_crayfish", 1, 0.05F, Rarity.UNCOMMON),
    LOBSTER("lobster", 1, 0.05F, Rarity.UNCOMMON),
    SHRIMP("shrimp", 1, 0.05F),
    CORAL_CRAB_TUBE("coral_crab_tube", 1, 0.05F, Rarity.RARE),
    CORAL_CRAB_BRAIN("coral_crab_brain", 1, 0.05F, Rarity.RARE),
    CORAL_CRAB_BUBBLE("coral_crab_bubble", 1, 0.05F, Rarity.RARE),
    CORAL_CRAB_FIRE("coral_crab_fire", 1, 0.05F, Rarity.RARE),
    CORAL_CRAB_HORN("coral_crab_horn", 1, 0.05F, Rarity.RARE),
    SNOW_CRAB("snow_crab", 1, 0.05F, Rarity.UNCOMMON),
    KING_CRAB("king_crab", 1, 0.05F, Rarity.RARE),
    SPIDER_CRAB("spider_crab", 1, 0.05F, Rarity.UNCOMMON),
    VERMILION_CRAB("vermilion_crab", 1, 0.05F, Rarity.RARE);

    private final String name;
    private final int healAmount;
    private final float saturationModifier;
    private final Rarity rarity;

    EnumFishType(String name, int healAmount) {
        this(name, healAmount, 0.1F);
    }

    EnumFishType(String name, int healAmount, Rarity rarity) {
        this(name, healAmount, 0.1F, rarity);
    }

    EnumFishType(String name, int healAmount, float saturationModifier) {
        this(name, healAmount, saturationModifier, Rarity.COMMON);
    }

    EnumFishType(String name, int healAmount, float saturationModifier, Rarity rarity) {
        this.name = name;
        this.healAmount = healAmount;
        this.saturationModifier = saturationModifier;
        this.rarity = rarity;
    }

    public String getName() {
        return this.name;
    }

    public int getHealAmount() {
        return healAmount;
    }

    public float getSaturationModifier() {
        return saturationModifier;
    }

    public Rarity getRarity() {
        return rarity;
    }

}
