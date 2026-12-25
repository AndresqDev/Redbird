package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.stats.api.StatsStatistics;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;

public final class LegacyStatsStatistics implements StatsStatistics {

    @Override
    public void decreaseMined(Player player, Material material) {
        NmsUtils.getInstance().decreaseStatistic(player, Statistic.MINE_BLOCK, material);
    }
}
