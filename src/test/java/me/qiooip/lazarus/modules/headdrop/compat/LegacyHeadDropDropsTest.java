package me.qiooip.lazarus.modules.headdrop.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyHeadDropDrops;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyHeadDropDropsTest {

    @Test
    void dropsNaturallyUsingLocationWorld() {
        Location location = mock(Location.class);
        World world = mock(World.class);
        ItemStack item = mock(ItemStack.class);
        when(location.getWorld()).thenReturn(world);

        new LegacyHeadDropDrops().dropNaturally(location, item);

        verify(world).dropItemNaturally(location, item);
    }
}
