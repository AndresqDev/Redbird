package me.qiooip.lazarus.modules.autosmelt.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltStatistics;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LegacyAutoSmeltStatisticsTest {

    @Test
    void increasesMineBlockStatisticThroughNms() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            NmsUtils nms = mock(NmsUtils.class);
            field.set(null, nms);
            Player player = mock(Player.class);
            new LegacyAutoSmeltStatistics().increaseMineBlock(player, Material.IRON_ORE);
            verify(nms).increaseStatistic(player, Statistic.MINE_BLOCK, Material.IRON_ORE);
        } finally {
            field.set(null, old);
        }
    }
}
