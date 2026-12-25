package me.qiooip.lazarus.modules.settings.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySettingsInventories;
import me.qiooip.lazarus.modules.settings.support.TestBukkitServer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacySettingsInventoriesTest {

    @Test
    void createsInventoryAndAppliesLoreThroughItemBuilder() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player player = mock(Player.class);
            Inventory inventory = mock(Inventory.class);
            when(server.server().createInventory(eq(player), eq(27), eq("Title"))).thenReturn(inventory);
            LegacySettingsInventories inventories = new LegacySettingsInventories();

            assertSame(inventory, inventories.createInventory(player, 27, "Title"));
            verify(server.server()).createInventory(eq(player), eq(27), eq("Title"));

            ItemStack item = mock(ItemStack.class);
            ItemMeta meta = server.server().getItemFactory().getItemMeta(org.bukkit.Material.STONE);
            when(item.getItemMeta()).thenReturn(meta);
            List<String> lore = Arrays.asList("one", "two");

            ItemStack result = inventories.applyLore(item, lore);

            assertSame(item, result);
            verify(meta).setLore(lore);
            verify(item).setItemMeta(meta);
        }
    }
}
