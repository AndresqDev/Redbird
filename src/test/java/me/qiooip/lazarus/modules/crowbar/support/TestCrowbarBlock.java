package me.qiooip.lazarus.modules.crowbar.support;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestCrowbarBlock {

    private final Block block;
    private final World world;
    private final Location location;
    private CreatureSpawner spawner;

    public TestCrowbarBlock(Material type, World.Environment environment) {
        this.block = mock(Block.class);
        this.world = mock(World.class);
        this.location = mock(Location.class);
        when(this.block.getType()).thenReturn(type);
        when(this.block.getWorld()).thenReturn(this.world);
        when(this.block.getLocation()).thenReturn(this.location);
        when(this.world.getEnvironment()).thenReturn(environment);
    }

    public TestCrowbarBlock withSpawner(EntityType spawnedType) {
        this.spawner = mock(CreatureSpawner.class);
        when(this.spawner.getSpawnedType()).thenReturn(spawnedType);
        when(this.block.getState()).thenReturn(this.spawner);
        return this;
    }

    public Block block() {
        return this.block;
    }

    public World world() {
        return this.world;
    }

    public Location location() {
        return this.location;
    }

    public CreatureSpawner spawner() {
        return this.spawner;
    }
}
