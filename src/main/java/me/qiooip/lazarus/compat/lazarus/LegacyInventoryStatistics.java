package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.inventory.api.InventoryStatistics;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;

public final class LegacyInventoryStatistics implements InventoryStatistics {

    @Override
    public void increaseMineBlock(Player player, Material material) {
        NmsUtils.getInstance().increaseStatistic(player, Statistic.MINE_BLOCK, material);
    }
}
