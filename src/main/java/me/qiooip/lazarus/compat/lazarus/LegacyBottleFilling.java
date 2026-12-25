package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.bottle.api.BottleFilling;
import org.bukkit.entity.Player;

public final class LegacyBottleFilling implements BottleFilling {

    @Override
    public void fillWaterBottles(Player player) {
        Lazarus.getInstance().getInventoryHandler().fillWaterBottles(player);
    }
}
