package me.qiooip.lazarus.modules.topcommands.support;

import org.bukkit.World;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestWorld {

    private final String name;
    private final World.Environment environment;
    private final World world;

    public TestWorld(String name, World.Environment environment) {
        this.name = name;
        this.environment = environment;
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn(this.name);
        when(this.world.getEnvironment()).thenReturn(this.environment);
    }

    public World asWorld() {
        return this.world;
    }
}
