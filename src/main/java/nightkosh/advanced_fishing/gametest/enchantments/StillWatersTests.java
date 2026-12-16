package nightkosh.advanced_fishing.gametest.enchantments;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import nightkosh.advanced_fishing.core.AFEnchantments;
import nightkosh.advanced_fishing.core.AFEntities;
import nightkosh.advanced_fishing.entity.projectile.AdvancedFishHook;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class StillWatersTests {

    public static void run(GameTestHelper helper) {
        var level = helper.getLevel();
        var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var curse = registry.getOrThrow(AFEnchantments.CURSE_OF_STILL_WATERS);
        helper.assertTrue(curse.value().getMaxLevel() == 3, "Expected three levels of Still Waters");
        helper.assertTrue(!Enchantment.areCompatible(curse, registry.getOrThrow(Enchantments.LURE)),
                "Still Waters must conflict with Lure");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int i = 1; i <= 3; i++) {
            var rod = new ItemStack(Items.FISHING_ROD);
            rod.enchant(registry.getOrThrow(Enchantments.LURE), i);
            var hook = new TestHook(player, level, rod, 0);
            helper.assertTrue(hook.speed() == 100 * i, "Wrong Lure bonus at level " + i);
        }
        int normalWait = new TestHook(player, level, new ItemStack(Items.FISHING_ROD), 0).waitTicks(helper, 0);
        for (int bonus : new int[]{0, 100, 300}) {
            if (bonus == 300) {
                helper.spawn(AFEntities.CHUM.get(), BlockPos.ZERO);
                var lureRod = new ItemStack(Items.FISHING_ROD);
                lureRod.enchant(registry.getOrThrow(Enchantments.LURE), 2);
                new TestHook(player, level, lureRod, 0).waitTicks(helper, 300);
            }
            for (int i = 1; i <= 3; i++) {
                var rod = new ItemStack(Items.FISHING_ROD);
                rod.enchant(curse, i);
                int speed = bonus - 100 * i;
                int wait = new TestHook(player, level, rod, bonus).waitTicks(helper, speed);
                if (speed <= 0) {
                    helper.assertTrue(wait == normalWait - speed, "Wrong wait for level " + i + " and bonus " + bonus);
                }
            }
        }
        helper.succeed();
    }

    private static final class TestHook extends AdvancedFishHook {
        TestHook(Player player, ServerLevel level, ItemStack rod, int bonus) {
            super(player, level, 0, bonus == 100 ? 1 : 0, rod);
        }

        int speed() {
            return lureSpeed;
        }

        int waitTicks(GameTestHelper helper, int expectedSpeed) {
            setPos(Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)));
            checkLuckAndLureSpeedBonus();
            int weather = level().isRaining() || level().isThundering() ? 100 : 0;
            helper.assertTrue(lureSpeed == expectedSpeed + weather, "Expected speed " + (expectedSpeed + weather) + ", got " + lureSpeed);
            random.setSeed(42);
            for (int i = 0; i < 50 && timeUntilLured <= 0; i++) {
                catchingFish(blockPosition());
            }
            return timeUntilLured;
        }
    }

}
