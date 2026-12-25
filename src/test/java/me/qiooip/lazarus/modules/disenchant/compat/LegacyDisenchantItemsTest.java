package me.qiooip.lazarus.modules.disenchant.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDisenchantItems;
import me.qiooip.lazarus.modules.disenchant.support.TestBukkitServer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyDisenchantItemsTest {

    @Test
    void createBookReturnsFreshPlainBook() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            LegacyDisenchantItems items = new LegacyDisenchantItems();
            ItemStack first = items.createBook();
            ItemStack second = items.createBook();

            assertEquals(Material.BOOK, first.getType());
            assertEquals(1, first.getAmount());
            assertEquals(0, first.getDurability());
            assertEquals(Material.BOOK, second.getType());
            org.junit.jupiter.api.Assertions.assertNotSame(first, second);
        }
    }
}
