package me.qiooip.lazarus.modules.bottle.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface BottleApi {

    ItemStack getBottle(Player player, int level);

    void fillWaterBottles(Player player);
}
