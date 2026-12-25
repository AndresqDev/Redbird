package me.qiooip.lazarus.modules.enderpearl.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface EnderPearlAbilities {

    EnderPearlLaunch prepareLaunch(Player player, ItemStack itemInHand, int defaultCooldown);

    ItemStack refundItem(Player player, EnderPearlRefund refund);
}
