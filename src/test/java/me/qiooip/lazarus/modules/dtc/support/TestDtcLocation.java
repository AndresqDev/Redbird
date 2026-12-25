package me.qiooip.lazarus.modules.dtc.support;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestDtcLocation {

    private TestDtcLocation() {
    }

    public static Location create(int x, int y, int z, Block block) {
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        when(world.getBlockAt(anyInt(), anyInt(), anyInt())).thenReturn(block);
        when(world.getBlockAt(any(Location.class))).thenReturn(block);
        return new Location(world, x, y, z);
    }
}
