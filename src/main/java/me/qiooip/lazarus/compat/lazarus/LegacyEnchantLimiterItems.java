package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterItems;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.entity.Player;

public final class LegacyEnchantLimiterItems implements EnchantLimiterItems {

    @Override
    public void updateInventory(Player player) {
        ItemUtils.updateInventory(player);
    }
}
