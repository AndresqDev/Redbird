package me.qiooip.lazarus.modules.border.support;

import org.bukkit.Location;
import org.bukkit.World;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBorderWorld {

    private final World world;
    private final World.Environment environment;

    public TestBorderWorld(World.Environment environment) {
        this.environment = environment;
        this.world = mock(World.class);
        when(this.world.getEnvironment()).thenReturn(environment);
    }

    public World world() {
        return this.world;
    }

    public World.Environment environment() {
        return this.environment;
    }

    public Location location(double x, double y, double z) {
        return new Location(this.world, x, y, z);
    }
}
