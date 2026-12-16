package nightkosh.advanced_fishing.core;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import org.apache.commons.lang3.mutable.MutableFloat;

import static nightkosh.advanced_fishing.ModAdvancedFishing.LOGGER;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class AFEnchantmentHelper {

    public static void applyItemFishedEventEffect(ItemFishedEvent event, Level level, Player player) {
        applyItemFishedEventEffect(event, level, player, level.getRandom());
    }

    public static void applyItemFishedEventEffect(ItemFishedEvent event, Level level, Player player, RandomSource random) {
        if (player != null && !level.isClientSide()) {
            var mainItem = player.getMainHandItem();
            var offhandItem = player.getOffhandItem();
            if (random.nextInt(10) < 3) {
                var ench = getEnchantmentHolder(level, AFEnchantments.CURSE_OF_FALSE_BITE);
                if (isEnchanted(ench, mainItem) || isEnchanted(ench, offhandItem)) {
                    if (AFConfig.DEBUG_MODE.get()) {
                        LOGGER.info("Event canceled due to CURSE_OF_FALSE_BITE");
                    }
                    event.setCanceled(true);
                    return;
                }
            }
            var ench = getEnchantmentHolder(level, AFEnchantments.CURSE_OF_THE_ABYSS);
            if (random.nextInt(10) < 2 &&
                    (isEnchanted(ench, mainItem) || isEnchanted(ench, offhandItem))) {
                if (AFConfig.DEBUG_MODE.get()) {
                    LOGGER.info("Summon drowned near player {} due to CURSE_OF_THE_ABYSS", player.getScoreboardName());
                }

                var hook = event.getHookEntity();
                var drowned = EntityTypes.DROWNED.create(level, EntitySpawnReason.TRIGGERED);
                drowned.snapTo(hook.getX(), hook.getY(), hook.getZ());
                if (level instanceof ServerLevel serverLevel) {
                    ParticlesManager.spawnLavaFishingParticles(serverLevel,
                            hook.getX(), hook.getY(), hook.getZ(),
                            30,
                            0, 1, 0, 0);


                    level.addFreshEntity(drowned);
                }
            }

            ench = getEnchantmentHolder(level, AFEnchantments.CURSE_OF_SCORCHING_LINE);
            if (isEnchanted(ench, mainItem) || isEnchanted(ench, offhandItem)) {
                if (AFConfig.DEBUG_MODE.get()) {
                    LOGGER.info("Ignite player {} due to CURSE_OF_SCORCHING_LINE", player.getScoreboardName());
                }
                player.igniteForSeconds(5);
            }
        }
    }

    public static int getFishingTimeReductionTicks(ServerLevel level, ItemStack rod, Player player) {
        // Vanilla clamps the combined effect to zero, which discards delays.
        var seconds = new MutableFloat(0);
        EnchantmentHelper.runIterationOnItem(rod, (enchantment, rank) ->
                enchantment.value().modifyFishingTimeReduction(level, rank, rod, player, seconds));
        return Math.round(seconds.floatValue() * 20);
    }

    public static int getLuckBonus(ServerLevel level, ItemStack fishingPole, Player player) {
        // Preserve negative totals that vanilla's getFishingLuckBonus clamps to zero.
        var luck = new MutableFloat(0);
        EnchantmentHelper.runIterationOnItem(fishingPole, (enchantment, rank) ->
                enchantment.value().modifyFishingLuckBonus(level, rank, fishingPole, player, luck));
        return luck.intValue();
    }

    public static boolean isEnchanted(Level level, ResourceKey<Enchantment> key, ItemStack item) {
        return isEnchanted(getEnchantmentHolder(level, key), item);
    }

    public static boolean isEnchanted(Holder<Enchantment> enchantment, ItemStack item) {
        return getLevel(enchantment, item) > 0;
    }

    public static int getLevel(Holder<Enchantment> enchantment, ItemStack item) {
        try {
            if (item == null) {
                return 0;
            } else {
                return EnchantmentHelper.getItemEnchantmentLevel(enchantment, item);
            }
        } catch (Exception e) {
            LOGGER.error("Cant get Enchantment", e);
            return 0;
        }
    }

    public static Holder<Enchantment> getEnchantmentHolder(Level level, ResourceKey<Enchantment> key) {
        return level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(key);
    }

}
