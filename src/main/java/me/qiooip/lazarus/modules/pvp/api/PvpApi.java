package me.qiooip.lazarus.modules.pvp.api;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.classes.PvpClass;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

public interface PvpApi extends PvpVisibility {

    boolean isAbilityItem(ItemStack item);

    AbilityItem getAbilityItem(ItemStack item);

    AbilityItem getAbilityItemByType(AbilityType type);

    int enderPearlCooldown(Player player, ItemStack itemInHand, int defaultCooldown);

    boolean enderPearlActivatesTimer(ItemStack itemInHand);

    ItemStack refundEnderPearlAbility(Player player, String abilityType);

    void removePlayerPotionEffect(Player player, PotionEffectType type);

    PvpClass getWarmupOrActivePvpClass(Player player);

    PvpClass getActivePvpClass(Player player);

    boolean sendMinerEffectInfo(CommandSender sender);
}
