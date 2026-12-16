package nightkosh.advanced_fishing.gametest.enchantments;

import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import nightkosh.advanced_fishing.core.AFEnchantmentHelper;
import nightkosh.advanced_fishing.core.AFItems;
import nightkosh.advanced_fishing.entity.projectile.AdvancedFishHook;

import java.util.List;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class CurseTestHelper {

    static Holder<Enchantment> checkCurse(GameTestHelper helper, ResourceKey<Enchantment> key, int max) {
        var curse = AFEnchantmentHelper.getEnchantmentHolder(helper.getLevel(), key);
        helper.assertTrue(curse.is(EnchantmentTags.CURSE), key + " missing curse tag");
        helper.assertTrue(curse.value().getMaxLevel() == max, key + " expected max level " + max);
        for (var item : List.of(Items.FISHING_ROD, AFItems.getBlazingFishingPole())) {
            helper.assertTrue(curse.value().isSupportedItem(new ItemStack(item)), key + " must support " + item);
        }
        helper.assertTrue(!curse.value().isSupportedItem(new ItemStack(Items.STICK)), key + " supports sticks");
        return curse;
    }

    @SafeVarargs
    static ItemFishedEvent catchFish(GameTestHelper helper, InteractionHand hand, ResourceKey<Enchantment>... curses) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var rod = new ItemStack(Items.FISHING_ROD);
        player.setItemInHand(InteractionHand.MAIN_HAND, rod);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(AFItems.getBlazingFishingPole()));
        for (var curse : curses) {
            player.getItemInHand(hand).enchant(AFEnchantmentHelper.getEnchantmentHolder(level, curse), 1);
        }
        var hook = new AdvancedFishHook(player, level, 0, 0, rod);
        hook.setPos(helper.absoluteVec(new Vec3(0.5, 1, 0.5)));
        return new ItemFishedEvent(List.of(new ItemStack(Items.COD)), 1, hook);
    }

    static void apply(GameTestHelper helper, ItemFishedEvent event, int bite, int abyss) {
        // Control both rolls without reseeding the world's random source.
        var rolls = new LegacyRandomSource(0) {
            private int index;

            @Override
            public int nextInt(int bound) {
                helper.assertTrue(bound == 10 && index < 2, "Unexpected fishing curse roll");
                return index++ == 0 ? bite : abyss;
            }
        };
        AFEnchantmentHelper.applyItemFishedEventEffect(event, helper.getLevel(), event.getEntity(), rolls);
    }

    static void checkDrowned(GameTestHelper helper, ItemFishedEvent event, int expected, String message) {
        var hook = event.getHookEntity();
        var mobs = helper.getLevel().getEntitiesOfClass(Drowned.class, hook.getBoundingBox().inflate(1),
                mob -> mob.tickCount == 0);
        try {
            helper.assertTrue(mobs.size() == expected, message + " expected " + expected + " Drowned, got " + mobs.size());
            for (var mob : mobs) {
                helper.assertTrue(mob.position().equals(hook.position()), message + " spawned Drowned away from hook");
            }
        } finally {
            mobs.forEach(Entity::discard);
        }
    }

}
