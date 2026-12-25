package me.qiooip.lazarus.modules.autosmelt.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltDrops;
import me.qiooip.lazarus.modules.autosmelt.support.TestBukkitServer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyAutoSmeltDropsTest {

    @Test
    void naturalDropUsesWorldAtBlockLocation() {
        Block block = mock(Block.class);
        World world = mock(World.class);
        Location location = mock(Location.class);
        ItemStack item = mock(ItemStack.class);
        when(block.getWorld()).thenReturn(world);
        when(block.getLocation()).thenReturn(location);

        new LegacyAutoSmeltDrops().dropNaturally(block, item);

        verify(world).dropItemNaturally(location, item);
    }

    @Test
    void inventoryDropUsesPlayerInventoryOrWorldWhenFull() {
        LegacyAutoSmeltDrops drops = new LegacyAutoSmeltDrops();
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
