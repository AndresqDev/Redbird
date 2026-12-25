package me.qiooip.lazarus.modules.king.support;

import org.bukkit.Location;
import org.bukkit.World;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestKingLocation {

    private TestKingLocation() {
    }

    public static Location create(int x, int y, int z) {
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        return new Location(world, x, y, z);
    }
}
