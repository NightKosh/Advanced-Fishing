package nightkosh.advanced_fishing.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import nightkosh.advanced_fishing.block_entity.CrabPotBlockEntity;
import nightkosh.advanced_fishing.core.AFBlocks;
import nightkosh.advanced_fishing.core.AFTLootTables;
import nightkosh.advanced_fishing.core.CatchManager;
import nightkosh.advanced_fishing.gui.CrabPotMenu;

import java.util.List;
import java.util.Map;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class CrabPotTests {

    private static final BlockPos POS = new BlockPos(1, 1, 1);
    private static final List<Item> JUNK = List.of(Items.BONE, Items.LEATHER, Items.STRING, Items.STICK, Items.INK_SAC);

    static void drops(GameTestHelper helper) {
        var level = helper.getLevel();
        var pot = AFBlocks.CRAB_POT.get();
        var table = level.getServer().reloadableRegistries().getLootTable(pot.getLootTable().orElseThrow());
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.BLOCK_STATE, pot.defaultBlockState())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(POS)))
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY);
        var normal = table.getRandomItems(params.create(LootContextParamSets.BLOCK), 1L);
        helper.assertTrue(normal.size() == 1 && normal.getFirst().is(pot.asItem()) && normal.getFirst().getCount() == 1,
                "Breaking a crab pot should drop exactly one pot");

        var explosion = params.withParameter(LootContextParams.EXPLOSION_RADIUS, 4.0F).create(LootContextParamSets.BLOCK);
        for (float roll : new float[]{0.24F, 0.26F}) {
            var drops = table.getRandomItems(explosion, new LegacyRandomSource(0) {
                @Override
                public float nextFloat() {
                    return roll;
                }
            });
            helper.assertTrue(roll < 0.25F ? drops.size() == 1 && drops.getFirst().is(pot.asItem()) : drops.isEmpty(),
                    "Unexpected crab pot drops for explosion roll " + roll + ": " + drops);
        }
        helper.succeed();
    }

    static void placeOnHopper(GameTestHelper helper) {
        var hopper = BlockPos.ZERO;
        var pos = hopper.above();
        var pot = AFBlocks.CRAB_POT.get();
        helper.setBlock(hopper, Blocks.HOPPER);
        helper.setBlock(pos, Blocks.WATER);
        helper.placeBlock(pos, pot, Direction.NORTH);
        helper.assertBlockPresent(pot, pos);
        helper.assertTrue(helper.getBlockState(pos).getValue(BlockStateProperties.WATERLOGGED),
                "The crab pot should remain waterlogged");

        helper.setBlock(hopper, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.ENABLED, false));
        helper.assertBlockPresent(pot, pos);
        helper.setBlock(hopper, Blocks.AIR);
        helper.assertBlockNotPresent(pot, pos);
        helper.succeed();
    }

    private static CrabPotBlockEntity place(GameTestHelper helper, boolean submerged) {
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS, submerged ? Blocks.WATER : Blocks.AIR);
        helper.placeBlock(POS, AFBlocks.CRAB_POT.get(), Direction.NORTH);
        helper.assertBlockPresent(AFBlocks.CRAB_POT.get(), POS);
        var pot = (CrabPotBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(POS));
        helper.assertTrue(pot.getBlockState().getValue(BlockStateProperties.WATERLOGGED) == submerged,
                "Unexpected waterlogged state");
        pot.setItem(0, new ItemStack(Items.ROTTEN_FLESH, 2));
        return pot;
    }

    private static void fillWater(GameTestHelper helper) {
        // Nine neighbors in the layer above, one beside the pot. The second block above is outside the cube.
        for (var pos : BlockPos.betweenClosed(POS.offset(-1, 1, -1), POS.offset(1, 1, 1))) {
            helper.setBlock(pos, Blocks.WATER);
        }
        helper.setBlock(POS.east(), Blocks.WATER);
        helper.setBlock(POS.above(2), Blocks.WATER);
    }

    private static void advance(GameTestHelper helper, CrabPotBlockEntity pot, int ticks, int roll) {
        advance(helper, pot, 1, ticks, roll);
    }

    private static void advance(GameTestHelper helper, CrabPotBlockEntity pot, int firstTick, int lastTick, int roll) {
        var random = new LegacyRandomSource(0) {
            @Override
            public int nextInt(int bound) {
                helper.assertTrue(bound == 100, "Expected a percentage roll");
                return roll;
            }
        };
        for (int tick = firstTick; tick <= lastTick; tick++) {
            pot.tick(helper.getLevel(), tick, random);
        }
    }

    private static void assertNoCatch(GameTestHelper helper, CrabPotBlockEntity pot, String reason) {
        for (int i = 1; i < pot.getContainerSize(); i++) {
            helper.assertTrue(pot.getItem(i).isEmpty(), "Unexpected catch: " + reason);
        }
    }

    static void water(GameTestHelper helper) {
        var pot = place(helper, false);
        fillWater(helper);
        advance(helper, pot, 600, 25);
        assertNoCatch(helper, pot, "dry pot");
        helper.setBlock(POS, pot.getBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        helper.setBlock(POS.east(), Blocks.AIR);
        advance(helper, pot, 600, 25);
        assertNoCatch(helper, pot, "only nine neighboring water blocks");
        helper.setBlock(POS.east(), Blocks.WATER);
        helper.setBlock(POS.above(2), Blocks.AIR);
        advance(helper, pot, 20, 25);
        assertNoCatch(helper, pot, "only one water block above");
        helper.setBlock(POS.above(2), Blocks.WATER);
        helper.setBlock(POS.above(), Blocks.AIR);
        helper.setBlock(POS.west(), Blocks.WATER);
        advance(helper, pot, 20, 25);
        assertNoCatch(helper, pot, "gap directly above pot");
        helper.assertTrue(pot.getItem(0).getCount() == 2, "Invalid water consumed bait");
        helper.setBlock(POS.west(), Blocks.AIR);
        helper.setBlock(POS.above(), Blocks.WATER);
        advance(helper, pot, 20, 25);
        helper.assertTrue(!pot.getItem(1).isEmpty(), "Expected catch with exactly ten neighbors and two blocks above");
        helper.succeed();
    }

    static void bait(GameTestHelper helper) {
        var pot = place(helper, true);
        fillWater(helper);
        helper.assertTrue(pot.getContainerSize() == 8, "Expected one bait and seven output slots");
        var bait = pot.getItem(0);
        helper.assertTrue(pot.canPlaceItem(0, bait) && !pot.canTakeItem(pot, 0, bait), "Invalid bait slot rules");
        helper.assertTrue(!pot.canPlaceItem(0, new ItemStack(Items.COD)), "Cod accepted as bait");
        for (int i = 1; i < 8; i++) {
            helper.assertTrue(!pot.canPlaceItem(i, bait) && pot.canTakeItem(pot, i, new ItemStack(Items.BONE)),
                    "Invalid output slot rules for slot " + i);
        }
        pot.setItem(0, ItemStack.EMPTY);
        advance(helper, pot, 600, 0);
        assertNoCatch(helper, pot, "no bait");
        pot.setItem(0, new ItemStack(Items.COD));
        advance(helper, pot, 600, 25);
        assertNoCatch(helper, pot, "wrong bait");
        helper.assertTrue(pot.getItem(0).is(Items.COD), "Wrong bait was consumed");
        pot.setItem(0, bait);
        advance(helper, pot, 580, 25);
        assertNoCatch(helper, pot, "timer advanced without valid bait");
        helper.succeed();
    }

    static void catchAndJunk(GameTestHelper helper) {
        var pot = place(helper, true);
        fillWater(helper);
        advance(helper, pot, 599, 24);
        assertNoCatch(helper, pot, "before 30 seconds");
        advance(helper, pot, 600, 600, 24);
        var junk = pot.getItem(1);
        helper.assertTrue(JUNK.contains(junk.getItem()) && junk.getCount() == 1, "Expected one junk item on roll 24");
        helper.assertTrue(pot.getItem(0).getCount() == 2, "Junk consumed bait");
        advance(helper, pot, 601, 1199, 25);
        helper.assertTrue(pot.getItem(2).isEmpty(), "Timer did not reset after junk");
        advance(helper, pot, 1200, 1200, 25);
        var caught = pot.getItem(2);
        helper.assertTrue(!caught.isEmpty() && !JUNK.contains(caught.getItem()), "Expected biome catch on roll 25");
        helper.assertTrue(pot.getItem(0).getCount() == 1, "Biome catch must consume one bait");
        helper.succeed();
    }

    static void storage(GameTestHelper helper) {
        var pot = place(helper, true);
        fillWater(helper);
        for (int i = 0; i < JUNK.size(); i++) {
            pot.setItem(i + 2, new ItemStack(JUNK.get(i), 63));
        }
        advance(helper, pot, 600, 0);
        helper.assertTrue(pot.getItem(1).isEmpty(), "Existing stacks should take priority over an empty slot");
        int total = 0;
        for (int i = 2; i <= 6; i++) {
            total += pot.getItem(i).getCount();
            pot.getItem(i).setCount(64);
        }
        helper.assertTrue(total == 5 * 63 + 1, "Junk did not merge into an existing stack");
        pot.setItem(1, new ItemStack(Items.STONE, 64));
        advance(helper, pot, 600, 0);
        helper.assertTrue(pot.getItem(7).getCount() == 1, "Last free slot was not used");
        pot.getItem(7).setCount(64);
        for (int roll : new int[]{0, 99}) {
            advance(helper, pot, 600, roll);
            helper.assertTrue(pot.getItem(0).getCount() == 2, "Full pot consumed bait");
            for (int i = 1; i <= 7; i++) {
                helper.assertTrue(pot.getItem(i).getCount() == 64, "Full stack changed at slot " + i);
            }
        }
        helper.succeed();
    }

    static void saveLoad(GameTestHelper helper) {
        var pot = place(helper, true);
        fillWater(helper);
        pot.setItem(7, new ItemStack(Items.BONE, 12));
        advance(helper, pot, 400, 25);

        var registries = helper.getLevel().registryAccess();
        var tag = pot.saveWithFullMetadata(registries);
        var loaded = BlockEntity.loadStatic(pot.getBlockPos(), pot.getBlockState(), tag, registries);
        helper.assertTrue(loaded instanceof CrabPotBlockEntity, "Failed to load crab pot");
        var restored = (CrabPotBlockEntity) loaded;
        helper.assertTrue(restored.getItem(0).is(Items.ROTTEN_FLESH) && restored.getItem(0).getCount() == 2,
                "Bait was not restored");
        helper.assertTrue(restored.getItem(7).is(Items.BONE) && restored.getItem(7).getCount() == 12,
                "Stored catch was not restored");
        advance(helper, restored, 401, 599, 25);
        helper.assertTrue(restored.getItem(1).isEmpty(), "Catch arrived early after loading");
        advance(helper, restored, 600, 600, 25);
        helper.assertTrue(!restored.getItem(1).isEmpty() && restored.getItem(0).getCount() == 1,
                "Catch timer did not resume after loading");
        helper.succeed();
    }

    static void menu(GameTestHelper helper) {
        var pot = place(helper, false);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var menu = new CrabPotMenu(1, player.getInventory(), pot);
        var bait = new ItemStack(Items.ROTTEN_FLESH, 3);
        var cod = new ItemStack(Items.COD);
        helper.assertTrue(menu.slots.size() == 44, "Expected eight pot slots and 36 player slots");
        helper.assertTrue(menu.getSlot(0).mayPlace(bait) && !menu.getSlot(0).mayPlace(cod), "Invalid menu bait filter");
        for (int i = 1; i < 8; i++) {
            helper.assertTrue(!menu.getSlot(i).mayPlace(bait), "Can insert into output slot " + i);
        }
        menu.getSlot(8).set(cod);
        helper.assertTrue(menu.quickMoveStack(player, 8).isEmpty() && menu.getSlot(8).getItem().is(Items.COD),
                "Shift-click moved non-bait into pot");
        menu.getSlot(9).set(bait);
        menu.quickMoveStack(player, 9);
        helper.assertTrue(pot.getItem(0).getCount() == 5 && !menu.getSlot(9).hasItem(), "Shift-click failed to merge bait");
        pot.setItem(7, new ItemStack(Items.BONE, 3));
        menu.quickMoveStack(player, 7);
        helper.assertTrue(pot.getItem(7).isEmpty() && player.getInventory().countItem(Items.BONE) == 3,
                "Shift-click failed to collect catch");
        helper.succeed();
    }

    static void biomes(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        var tables = Map.of(
                AFTLootTables.CRAB_POT_DEFAULT, List.of(Biomes.PLAINS, Biomes.RIVER, Biomes.SNOWY_PLAINS, Biomes.LUSH_CAVES),
                AFTLootTables.CRAB_POT_SWAMP, List.of(Biomes.SWAMP, Biomes.MANGROVE_SWAMP),
                AFTLootTables.CRAB_POT_OCEAN, List.of(Biomes.OCEAN, Biomes.BEACH, Biomes.LUKEWARM_OCEAN),
                AFTLootTables.CRAB_POT_OCEAN_COLD, List.of(Biomes.COLD_OCEAN, Biomes.FROZEN_OCEAN),
                AFTLootTables.CRAB_POT_OCEAN_WARM, List.of(Biomes.WARM_OCEAN),
                AFTLootTables.CRAB_POT_OCEAN_DEEP, List.of(Biomes.DEEP_OCEAN, Biomes.DEEP_FROZEN_OCEAN, Biomes.DEEP_COLD_OCEAN),
                AFTLootTables.CRAB_POT_SULFUR_CAVES, List.of(Biomes.SULFUR_CAVES),
                AFTLootTables.CRAB_POT_SNOWY_CAVE, List.of(Biomes.ICE_CAVES));
        tables.forEach((table, biomes) -> biomes.forEach(key -> {
            var actual = CatchManager.getCrabPotTable(registry.getOrThrow(key));
            helper.assertTrue(table.equals(actual), key + " expected " + table + ", got " + actual);
        }));
        helper.succeed();
    }

}
