package me.qiooip.lazarus.modules.stats.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStatsInventories;
import me.qiooip.lazarus.compat.lazarus.LegacyStatsItems;
import me.qiooip.lazarus.compat.lazarus.LegacyStatsStatistics;
import me.qiooip.lazarus.modules.stats.support.TestBukkitServer;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyStatsAdaptersTest {

    @Test
    void itemsAdapterChecksOresAndCreatesTranslatedNamedItems() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            LegacyStatsItems items = new LegacyStatsItems();
            assertTrue(items.isOre(Material.DIAMOND_ORE));
            assertTrue(items.isOre(Material.EMERALD_ORE));
            assertTrue(items.isOre(Material.GOLD_ORE));
            assertTrue(items.isOre(Material.IRON_ORE));
            assertTrue(items.isOre(Material.LAPIS_ORE));
            assertTrue(items.isOre(Material.REDSTONE_ORE));
            assertTrue(items.isOre(Material.GLOWING_REDSTONE_ORE));
            assertTrue(items.isOre(Material.COAL_ORE));
            assertTrue(items.isOre(Material.QUARTZ_ORE));
            assertFalse(items.isOre(Material.STONE));
            assertFalse(items.isOre(Material.AIR));

            ItemStack base = mock(ItemStack.class);
            ItemMeta meta = Bukkit.getItemFactory().getItemMeta(Material.DIAMOND);
            when(base.getItemMeta()).thenReturn(meta);

            ItemStack built = items.createNamedItem(base, "&aKills: &77");

            assertSame(base, built);
            assertEquals("§aKills: §77", meta.getDisplayName());
            verify(base).setItemMeta(meta);
        }
    }

    @Test
    void inventoriesAdapterDelegatesToBukkitCreateInventory() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Inventory inventory = mock(Inventory.class);
            when(server.server().createInventory(isNull(), eq(9), eq("Title"))).thenReturn(inventory);

            Inventory created = new LegacyStatsInventories().createInventory(9, "Title");

            assertSame(inventory, created);
            verify(server.server()).createInventory(isNull(), eq(9), eq("Title"));
        }
    }

    @Test
    void statisticsAdapterDelegatesToNmsUtils() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            NmsUtils nms = mock(NmsUtils.class);
            field.set(null, nms);
            Player player = mock(Player.class);

            new LegacyStatsStatistics().decreaseMined(player, Material.DIAMOND_ORE);

            verify(nms).decreaseStatistic(player, Statistic.MINE_BLOCK, Material.DIAMOND_ORE);
        } finally {
            field.set(null, old);
        }
    }
}
