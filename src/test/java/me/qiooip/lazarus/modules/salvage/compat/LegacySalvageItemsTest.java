package me.qiooip.lazarus.modules.salvage.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySalvageItems;
import me.qiooip.lazarus.modules.salvage.support.TestBukkitServer;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacySalvageItemsTest {

    @Test
    void delegatesSalvageableChecksBuilderCreationRemovalAndNames() throws Exception {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            EnchantmentStorageMeta storageMeta = mock(EnchantmentStorageMeta.class);
            when(server.server().getItemFactory().getItemMeta(Material.ENCHANTED_BOOK))
                .thenReturn(storageMeta);
            Field field = ItemUtils.class.getDeclaredField("ITEMS_BY_MATERIAL");
            field.setAccessible(true);
            Object old = field.get(null);
            try {
                Map<String, String> names = new HashMap<>();
                names.put("276:0", "DiamondSword");
                names.put("264:0", "Diamond");
                names.put("403:0", "EnchantedBook");
                field.set(null, names);
                LegacySalvageItems items = new LegacySalvageItems();

                assertTrue(items.isSalvageable(Material.DIAMOND_SWORD));
                assertFalse(items.isSalvageable(Material.STONE));

                ItemStack damaged = new ItemStack(Material.DIAMOND_SWORD, 1, (short) 10);
                ItemStack reference = items.cloneWithZeroDurability(damaged);
                assertEquals(Material.DIAMOND_SWORD, reference.getType());
                assertEquals(0, reference.getDurability());
                assertEquals(10, damaged.getDurability());

                ItemStack created = items.createItem(Material.DIAMOND, 2);
                assertEquals(Material.DIAMOND, created.getType());
                assertEquals(2, created.getAmount());
                assertEquals("Diamond", items.itemName(created));
                assertEquals("DiamondSword", items.itemName(reference));

                ItemStack book = items.createEnchantedBook(Enchantment.DAMAGE_ALL, 2);
                assertEquals(Material.ENCHANTED_BOOK, book.getType());
                assertEquals(1, book.getAmount());
                verify(storageMeta).addStoredEnchant(Enchantment.DAMAGE_ALL, 2, false);
                assertEquals("EnchantedBook", items.itemName(book));

                Player player = mock(Player.class);
                PlayerInventory inventory = mock(PlayerInventory.class);
                ItemStack hand = mock(ItemStack.class);
                when(hand.getAmount()).thenReturn(1);
                when(player.getItemInHand()).thenReturn(hand);
                when(player.getInventory()).thenReturn(inventory);
                items.removeOneItem(player);
                verify(inventory).setItemInHand(any(ItemStack.class));
            } finally {
                field.set(null, old);
            }
        }
    }
}
