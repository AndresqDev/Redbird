package me.qiooip.lazarus.modules.salvage.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySalvageDrops;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacySalvageDropsTest {

    @Test
    void inventoryDropUsesPlayerInventoryOrWorldWhenFull() {
        LegacySalvageDrops drops = new LegacySalvageDrops();
        ItemStack item = mock(ItemStack.class);
        Player player = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.firstEmpty()).thenReturn(0);
        drops.addToInventoryOrDrop(player, item);
        verify(inventory).addItem(item);

        when(inventory.firstEmpty()).thenReturn(-1);
        World world = mock(World.class);
        Location location = mock(Location.class);
        when(player.getWorld()).thenReturn(world);
        when(player.getLocation()).thenReturn(location);
        drops.addToInventoryOrDrop(player, item);
        verify(world).dropItemNaturally(location, item);
    }
}
