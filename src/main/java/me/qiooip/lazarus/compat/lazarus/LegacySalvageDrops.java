package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.salvage.api.SalvageDrops;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class LegacySalvageDrops implements SalvageDrops {

    @Override
    public void addToInventoryOrDrop(Player player, ItemStack item) {
        PlayerUtils.addToInventoryOrDropToFloor(player, item);
    }
}
