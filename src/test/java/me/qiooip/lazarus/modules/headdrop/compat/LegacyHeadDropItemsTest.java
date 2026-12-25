package me.qiooip.lazarus.modules.headdrop.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyHeadDropItems;
import me.qiooip.lazarus.modules.headdrop.support.TestBukkitServer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyHeadDropItemsTest {

    @Test
    void createsNamedSkullItemWithOwnerThroughItemBuilder() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            SkullMeta meta = mock(SkullMeta.class);
            when(server.server().getItemFactory().getItemMeta(Material.SKULL_ITEM)).thenReturn(meta);
            LegacyHeadDropItems items = new LegacyHeadDropItems();

            ItemStack skull = items.createSkull("§bSteve's head", "Steve");

            assertEquals(Material.SKULL_ITEM, skull.getType());
            assertEquals(1, skull.getAmount());
            assertEquals((short) 3, skull.getDurability());
            verify(meta).setDisplayName("§bSteve's head");
            verify(meta).setOwner("Steve");
        }
    }
}
