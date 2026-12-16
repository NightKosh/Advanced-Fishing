package nightkosh.advanced_fishing.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import nightkosh.advanced_fishing.api.fishing_catch.ICatch;
import nightkosh.advanced_fishing.api.fishing_catch.ICatchManager;
import nightkosh.advanced_fishing.api.fishing_catch.ILiquidCatch;
import nightkosh.advanced_fishing.api.fishing_catch.IWaterCondition;

import javax.annotation.Nullable;
import java.util.*;

import static nightkosh.advanced_fishing.ModAdvancedFishing.LOGGER;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class CatchManager implements ICatchManager {

    public enum WaterCatchType { JUNK, FISH, TREASURE }

    public static final CatchManager INSTANCE = new CatchManager();
    private static final int BASE_TREASURE_CHANCE = 3;
    private static final int BASE_WATER_JUNK_CHANCE = 20;
    private static final int MAX_WATER_JUNK_CHANCE = 70;
    private static final int WATER_JUNK_REDUCTION_PER_LUCK = 5;

    private static final Map<Block, ICatch> CATCH = new HashMap<>();
    private static final Map<IWaterCondition, ILiquidCatch> CATCH_WATER = new HashMap<>();
    private static final Map<IWaterCondition, ILiquidCatch> CATCH_LAVA = new HashMap<>();

    static {
        CATCH.put(Blocks.WATER, CatchManager::getWaterCatch);
        CATCH.put(Blocks.LAVA, CatchManager::getLavaCatch);

        CATCH_WATER.put(h -> h.is(BiomeTags.IS_OCEAN), CatchManager::getOceanCatch);
        CATCH_WATER.put(h -> h.is(BiomeTags.IS_BEACH), CatchManager::getBeachCatch);
        CATCH_WATER.put(h -> h.is(BiomeTags.IS_END), CatchManager::getEndCatch);
        CATCH_WATER.put(h -> h.is(Biomes.DEEP_DARK), CatchManager::getDeepDarkCatch);
        CATCH_WATER.put(h -> h.is(Biomes.SULFUR_CAVES), CatchManager::getSulfurCavesCatch);
        CATCH_WATER.put(h -> h.is(Biomes.DRIPSTONE_CAVES), CatchManager::getDripstoneCavesCatch);
        CATCH_WATER.put(h -> h.is(Biomes.LUSH_CAVES), CatchManager::getLushCavesCatch);
        CATCH_WATER.put(h -> h.is(Biomes.ICE_CAVES), CatchManager::getIceCavesCatch);
        CATCH_WATER.put(h -> {
            return h.is(Biomes.DESERT)
                    || h.is(Biomes.BADLANDS)
                    || h.is(Biomes.ERODED_BADLANDS)
                    || h.is(Biomes.WOODED_BADLANDS)
                    || h.is(Biomes.SAVANNA)
                    || h.is(Biomes.SAVANNA_PLATEAU)
                    || h.is(Biomes.WINDSWEPT_SAVANNA);//TODO tags?
        }, CatchManager::getSandyCatch);
        CATCH_WATER.put(h -> {
            return h.is(Biomes.SNOWY_PLAINS)
                    || h.is(Biomes.ICE_SPIKES)
                    || h.is(Biomes.SNOWY_TAIGA)
                    || h.is(Biomes.GROVE)
                    || h.is(Biomes.SNOWY_SLOPES)
                    || h.is(Biomes.FROZEN_RIVER)
                    || h.is(Biomes.SNOWY_BEACH)
                    || h.is(Biomes.FROZEN_OCEAN)
                    || h.is(Biomes.DEEP_FROZEN_OCEAN);//TODO tags?
        }, CatchManager::getSnowyCatch);
        CATCH_WATER.put(h -> {
            return h.is(Biomes.SWAMP) || h.is(Biomes.MANGROVE_SWAMP);//TODO tags?
        }, CatchManager::getSwampCatch);
        CATCH_WATER.put(h -> h.is(BiomeTags.IS_JUNGLE), CatchManager::getJungleCatch);
        CATCH_WATER.put(h -> {
            return h.is(Biomes.MUSHROOM_FIELDS);//TODO tags?
        }, CatchManager::getMushroomCatch);

        CATCH_LAVA.put(h -> h.is(Biomes.BASALT_DELTAS), CatchManager::getBasaltDeltas);
        CATCH_LAVA.put(h -> h.is(Biomes.CRIMSON_FOREST) || h.is(Biomes.WARPED_FOREST), CatchManager::getNetherForests);
        CATCH_LAVA.put(h -> h.is(Biomes.NETHER_WASTES), CatchManager::getNetherWastes);
        CATCH_LAVA.put(h -> h.is(Biomes.SOUL_SAND_VALLEY), CatchManager::getNetherSoulSandValley);
    }

    @Override
    public void addCatch(Block block, ICatch fishingCatch) {
        CATCH.put(block, fishingCatch);
    }

    @Override
    public void addWaterCatch(IWaterCondition condition, ILiquidCatch waterCatch) {
        CATCH_WATER.put(condition, waterCatch);
    }

    @Override
    public ICatch getICatch(Level level, BlockPos pos, Block block) {
        if (AFConfig.DEBUG_MODE.get()) {
            LOGGER.info("--------------------------------");
            LOGGER.info("Fishing in : " + block.toString());
        }
        if (!CATCH.containsKey(block)) {
            block = findLiquid(level, pos).orElse(block);
            LOGGER.info("New fishing block : " + block.toString());
        }
        return CATCH.getOrDefault(block, CatchManager::getWaterCatch);
    }

    private Optional<Block> findLiquid(Level level, BlockPos pos) {
        if (AFConfig.DEBUG_MODE.get()) {
            LOGGER.info("Got wrong hook position. Going to find correct one");
        }
        if (level.getBlockState(pos.north()).is(Blocks.AIR)) {
            var block = findLiquid(level, pos.below());
            if (CATCH.containsKey(block.orElse(Blocks.BEDROCK))) {
                return block;
            }
        }
        var block = level.getBlockState(pos.north()).getBlock();
        if (CATCH.containsKey(block)) {
            return Optional.of(block);
        } else {
            block = level.getBlockState(pos.south()).getBlock();
            if (CATCH.containsKey(block)) {
                return Optional.of(block);
            } else {
                block = level.getBlockState(pos.east()).getBlock();
                if (CATCH.containsKey(block)) {
                    return Optional.of(block);
                } else {
                    block = level.getBlockState(pos.west()).getBlock();
                    if (CATCH.containsKey(block)) {
                        return Optional.of(block);
                    }
                }
            }
        }
        return Optional.of(block);
    }

    public static List<ItemStack> getWaterCatch(LootParams.Builder lootBuilder, Level level, BlockPos pos, float luck) {
        return getWaterCatch(lootBuilder, level, pos, luck, true);
    }

    public static List<ItemStack> getWaterCatch(LootParams.Builder lootBuilder, Level level, BlockPos pos, float luck, boolean withJunk) {
        var type = getWaterCatchType(level.getRandom().nextInt(100), luck, withJunk);
        if (AFConfig.DEBUG_MODE.get()) {
            LOGGER.info("Get fishing catch from water: {}", type);
        }
        return switch (type) {
            case JUNK -> getCatch(lootBuilder, level, AFTLootTables.FISHING_JUNK);
            case TREASURE -> getCatch(lootBuilder, level, AFTLootTables.FISHING_TREASURE);
            case FISH -> getWaterFish(lootBuilder, level, level.getBiome(pos), pos.getY(), luck);
        };
    }

    public static WaterCatchType getWaterCatchType(int roll, float luck, boolean withJunk) {
        int luckLevel = Math.round(luck);
        int junkChance = Math.clamp(
                BASE_WATER_JUNK_CHANCE - luckLevel * WATER_JUNK_REDUCTION_PER_LUCK,
                0, MAX_WATER_JUNK_CHANCE);
        if (withJunk && roll < junkChance) {
            return WaterCatchType.JUNK;
        }
        return roll < 100 - (BASE_TREASURE_CHANCE + luckLevel) ?
                WaterCatchType.FISH :
                WaterCatchType.TREASURE;
    }

    public static List<ItemStack> getWaterFish(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder,
                                                int y, float luck) {
        List<ItemStack> list = new ArrayList<>();
        if (isInDefaultCave(biomeHolder, y)) {
            var caveTable = getCaveTable(y);
            if (AFConfig.DEBUG_MODE.get()) {
                LOGGER.info("Fishing at Y {} using {}", y, caveTable);
            }
            list.addAll(getCatch(lootBuilder, level, caveTable));
        } else {
            if (AFConfig.DEBUG_MODE.get()) {
                LOGGER.info("Fishing in " + getBiomeRes(biomeHolder));
            }

            for (var condition : CATCH_WATER.keySet()) {
                if (condition.shouldGetCatch(biomeHolder)) {
                    list.addAll(CATCH_WATER.get(condition).getCatch(lootBuilder, level, biomeHolder, luck));
                }
            }
        }

        // in case of unsupported biomes or other problems get default catch
        if (list.isEmpty()) {
            if (AFConfig.DEBUG_MODE.get()) {
                LOGGER.info("No specific catch! Trying to get default catch.");
            }
            return getFishOrVanilla(lootBuilder, level, AFTLootTables.FISHING);
        }

        return list;
    }

    public static List<ItemStack> getFishOrVanilla(LootParams.Builder lootBuilder, Level level, Identifier table) {
        var fish = getCatch(lootBuilder, level, table);
        if (fish.isEmpty()) {
            if (AFConfig.DEBUG_MODE.get()) {
                LOGGER.info("No catch from {}. Trying to get vanilla catch.", table);
            }
            return getCatch(lootBuilder, level, AFTLootTables.FISHING_VANILLA);
        }
        return fish;
    }

    public static boolean isInDefaultCave(Holder<Biome> biome, int y) {
        return y <= 30 && !biome.is(BiomeTags.IS_CAVE);
    }

    public static Identifier getCaveTable(int y) {
        if (y >= 15) {
            return AFTLootTables.FISHING_CAVE_30;
        } else if (y >= 0) {
            return AFTLootTables.FISHING_CAVE_15;
        } else if (y >= -15) {
            return AFTLootTables.FISHING_CAVE_0;
        } else if (y >= -30) {
            return AFTLootTables.FISHING_CAVE__15;
        } else if (y >= -45) {
            return AFTLootTables.FISHING_CAVE__30;
        }
        return AFTLootTables.FISHING_CAVE__45;
    }

    public static List<ItemStack> getOceanCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        if (biomeHolder.is(BiomeTags.IS_DEEP_OCEAN)) {
            return getCatch(lootBuilder, level, AFTLootTables.FISHING_OCEAN_DEEP);
        } else {
            return getCatch(lootBuilder, level, AFTLootTables.FISHING_OCEAN);
        }
    }

    public static List<ItemStack> getBeachCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_OCEAN);
    }

    public static List<ItemStack> getIceCavesCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_ICE_CAVES);
    }

    public static List<ItemStack> getDripstoneCavesCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_DRIPSTONE_CAVES);
    }

    public static List<ItemStack> getLushCavesCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_LUSH_CAVES);
    }

    public static List<ItemStack> getSulfurCavesCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_SULFUR_CAVES);
    }

    public static List<ItemStack> getDeepDarkCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_DEEP_DARK);
    }

    public static List<ItemStack> getEndCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_END);
    }

    public static List<ItemStack> getSandyCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_SANDY);
    }

    public static List<ItemStack> getSnowyCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_SNOWY);
    }

    public static List<ItemStack> getSwampCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_SWAMP);
    }

    public static List<ItemStack> getJungleCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_JUNGLE);
    }

    public static List<ItemStack> getMushroomCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_MUSHROOM);
    }

    public static List<ItemStack> getDeadCatch(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_DEAD);
    }

    public static List<ItemStack> getLavaCatch(LootParams.Builder lootBuilder, Level level, BlockPos pos, float luck) {
        return getLavaCatch(lootBuilder, level, level.getBiome(pos), luck, level.getRandom());
    }

    public static List<ItemStack> getLavaCatch(
            LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck, RandomSource random) {
        if (AFConfig.DEBUG_MODE.get()) {
            LOGGER.info("Get fishing catch from lava, fishing in " + getBiomeRes(biomeHolder));
        }

        if (biomeHolder.is(BiomeTags.IS_NETHER)) {
            if (!isNetherTreasure(random, luck)) {
                List<ItemStack> list = new ArrayList<>();
                if (AFConfig.DEBUG_MODE.get()) {
                    LOGGER.info("Fishing in " + getBiomeRes(biomeHolder));
                }

                for (var condition : CATCH_LAVA.keySet()) {
                    if (condition.shouldGetCatch(biomeHolder)) {
                        list.addAll(CATCH_LAVA.get(condition).getCatch(lootBuilder, level, biomeHolder, luck));
                    }
                }

                if (list.isEmpty()) {
                    if (AFConfig.DEBUG_MODE.get()) {
                        LOGGER.info("No specific catch! Trying to get default catch.");
                    }
                    list = getCatch(lootBuilder, level, AFTLootTables.FISHING_NETHER);
                }
                return list;
            } else {
                return getCatch(lootBuilder, level, AFTLootTables.FISHING_NETHER_TREASURE);
            }
        } else {
            return getCatch(lootBuilder, level, AFTLootTables.FISHING_LAVA);
        }
    }

    public static List<ItemStack> getBasaltDeltas(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_NETHER_BASALT_DELTAS);
    }

    public static List<ItemStack> getNetherForests(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_NETHER_FORESTS);
    }

    public static List<ItemStack> getNetherWastes(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_NETHER_WASTES);
    }

    public static List<ItemStack> getNetherSoulSandValley(LootParams.Builder lootBuilder, Level level, Holder<Biome> biomeHolder, float luck) {
        return getCatch(lootBuilder, level, AFTLootTables.FISHING_NETHER_SOUL_SAND_VALLEY);
    }

    public static List<ItemStack> getCatch(LootParams.Builder lootBuilder, Level level, Identifier lootTableRes) {
        var fishingCatch = level.getServer()
                .reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, lootTableRes))
                .getRandomItems(lootBuilder.create(LootContextParamSets.FISHING));

        if (AFConfig.DEBUG_MODE.get() && !fishingCatch.isEmpty()) {
            LOGGER.info("You catch next items : ");
            for (var c : fishingCatch) {
                LOGGER.info("- {} x{}", c.getHoverName().getString(), c.getCount());
            }
        }

        return fishingCatch;
    }

    @Nullable
    public static Identifier getBiomeRes(Holder<Biome> biomeHolder) {
        return biomeHolder.unwrapKey()
                .map(ResourceKey::identifier)
                .orElse(null);
    }

    public static boolean isNetherTreasure(RandomSource random, float luck) {
        return getChance(random, luck) >= 100 - BASE_TREASURE_CHANCE;
    }

    public static int getChance(RandomSource random, float luck) {
        return random.nextInt(100) + Math.round(luck);
    }

    public static Identifier getCrabPotTable(Holder<Biome> biome) {
        if (biome.is(Biomes.SULFUR_CAVES)) {
            return AFTLootTables.CRAB_POT_SULFUR_CAVES;
        }
        if (biome.is(Biomes.ICE_CAVES)) {
            return AFTLootTables.CRAB_POT_SNOWY_CAVE;
        }
        if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) {
            return AFTLootTables.CRAB_POT_SWAMP;
        }
        if (biome.is(BiomeTags.IS_DEEP_OCEAN)) {
            return AFTLootTables.CRAB_POT_OCEAN_DEEP;
        }
        if (biome.is(Biomes.WARM_OCEAN)) {
            return AFTLootTables.CRAB_POT_OCEAN_WARM;
        }
        if (biome.is(Biomes.COLD_OCEAN) || biome.is(Biomes.FROZEN_OCEAN)) {
            return AFTLootTables.CRAB_POT_OCEAN_COLD;
        }
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH)) {
            return AFTLootTables.CRAB_POT_OCEAN;
        }
        return AFTLootTables.CRAB_POT_DEFAULT;
    }

}
