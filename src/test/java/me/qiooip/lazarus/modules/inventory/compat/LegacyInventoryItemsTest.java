package me.qiooip.lazarus.modules.inventory.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyInventoryItems;
import me.qiooip.lazarus.modules.inventory.support.TestBukkitServer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyInventoryItemsTest {

    @Test
    void createsBasePotionItem() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            ItemStack bottle = new LegacyInventoryItems().createWaterBottle();
            assertEquals(Material.POTION, bottle.getType());
            assertEquals(1, bottle.getAmount());
            assertEquals((short) 0, bottle.getDurability());
        }
    }
}
