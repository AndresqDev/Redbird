package me.qiooip.lazarus.modules.bottle.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyBottleItems;
import me.qiooip.lazarus.modules.bottle.support.TestBukkitServer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyBottleItemsTest {

    @Test
    void createBottleBuildsNamedLoreItemAndDelegatesInventoryOperations() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            LegacyBottleItems items = new LegacyBottleItems();
            List<String> lore = Arrays.asList("§bContains: §75 exp levels.", "§bRight click.");
            ItemStack bottle = items.createBottle("§6§lExp Bottle", lore);

            assertEquals(Material.EXP_BOTTLE, bottle.getType());
            ItemMeta meta = bottle.getItemMeta();
            assertEquals("§6§lExp Bottle", meta.getDisplayName());
            assertEquals(lore, meta.getLore());

            Player player = mock(Player.class);
            PlayerInventory inventory = mock(PlayerInventory.class);
            ItemStack hand = mock(ItemStack.class);
            when(hand.getAmount()).thenReturn(1);
            when(player.getItemInHand()).thenReturn(hand);
            when(player.getInventory()).thenReturn(inventory);
            items.removeOneItem(player);
            verify(inventory).setItemInHand(any(ItemStack.class));

            ItemStack added = mock(ItemStack.class);
            when(inventory.firstEmpty()).thenReturn(0);
            items.addToInventoryOrDrop(player, added);
            verify(inventory).addItem(added);
        }
    }
}
