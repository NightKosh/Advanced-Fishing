package nightkosh.advanced_fishing.gametest.enchantments;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import nightkosh.advanced_fishing.core.AFEnchantmentHelper;
import nightkosh.advanced_fishing.core.AFEnchantments;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class MisfortuneTests {

    public static void run(GameTestHelper helper) {
        var level = helper.getLevel();
        var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var curse = registry.getOrThrow(AFEnchantments.CURSE_OF_MISFORTUNE_OF_THE_SEA);
        var luck = registry.getOrThrow(Enchantments.LUCK_OF_THE_SEA);
        helper.assertTrue(curse.value().getMaxLevel() == 3, "Expected three levels of Misfortune");
        helper.assertTrue(!Enchantment.areCompatible(curse, luck), "Misfortune must conflict with Luck of the Sea");

        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var rod = new ItemStack(Items.FISHING_ROD);
        helper.assertTrue(AFEnchantmentHelper.getLuckBonus(level, rod, player) == 0, "Unexpected base luck");
        for (int i = 1; i <= 3; i++) {
            var cursed = rod.copy();
            cursed.enchant(curse, i);
            helper.assertTrue(AFEnchantmentHelper.getLuckBonus(level, cursed, player) == -10 * i,
                    "Wrong Misfortune penalty at level " + i);
            var lucky = rod.copy();
            lucky.enchant(luck, i);
            helper.assertTrue(AFEnchantmentHelper.getLuckBonus(level, lucky, player) == i,
                    "Wrong Luck of the Sea bonus at level " + i);
        }
        helper.succeed();
    }

}
