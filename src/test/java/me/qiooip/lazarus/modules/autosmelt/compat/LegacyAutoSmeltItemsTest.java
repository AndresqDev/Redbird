package me.qiooip.lazarus.modules.autosmelt.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltItems;
import me.qiooip.lazarus.modules.autosmelt.support.TestBukkitServer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyAutoSmeltItemsTest {

    @Test
    void createsPlainIngotItemsThroughItemBuilder() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            LegacyAutoSmeltItems items = new LegacyAutoSmeltItems();
            ItemStack iron = items.createItem(Material.IRON_INGOT);
            ItemStack gold = items.createItem(Material.GOLD_INGOT);

            assertEquals(Material.IRON_INGOT, iron.getType());
            assertEquals(1, iron.getAmount());
            assertEquals(Material.GOLD_INGOT, gold.getType());
            assertEquals(1, gold.getAmount());
        }
    }
}
