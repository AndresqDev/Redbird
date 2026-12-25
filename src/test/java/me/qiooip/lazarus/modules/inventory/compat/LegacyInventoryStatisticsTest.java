package me.qiooip.lazarus.modules.inventory.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyInventoryStatistics;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LegacyInventoryStatisticsTest {

    @Test
    void delegatesToNmsUtilsMineBlockStatistic() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            NmsUtils nms = mock(NmsUtils.class);
            field.set(null, nms);
            Player player = mock(Player.class);
            new LegacyInventoryStatistics().increaseMineBlock(player, Material.STONE);
            verify(nms).increaseStatistic(player, Statistic.MINE_BLOCK, Material.STONE);
        } finally {
            field.set(null, old);
        }
    }
}
