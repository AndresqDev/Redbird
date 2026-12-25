package me.qiooip.lazarus.modules.endportal.support;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBlockGrid {

    private final World world;
    private final Map<String, Block> blocks = new HashMap<>();
    private final Map<String, Material> types = new HashMap<>();

    public TestBlockGrid() {
        this.world = mock(World.class);
        when(this.world.getBlockAt(anyInt(), anyInt(), anyInt())).thenAnswer(invocation -> {
            String key = key(invocation.getArgument(0), invocation.getArgument(1),
                invocation.getArgument(2));
            Block block = this.blocks.get(key);
            if(block == null) {
                throw new AssertionError("Unprepared block: " + key);
            }
            return block;
        });
    }

    public Block prepare(int x, int y, int z, Material material) {
        String key = key(x, y, z);
        if(this.blocks.containsKey(key)) {
            throw new AssertionError("Block already prepared: " + key);
        }
        Material[] current = { material };
        Block block = mock(Block.class);
        when(block.getType()).thenAnswer(invocation -> current[0]);
        doAnswer(invocation -> {
            current[0] = invocation.getArgument(0);
            this.types.put(key, current[0]);
            return null;
        }).when(block).setType(any(Material.class));
        this.blocks.put(key, block);
        this.types.put(key, material);
        return block;
    }

    public Material typeAt(int x, int y, int z) {
        return this.types.get(key(x, y, z));
    }

    public Location at(int x, int y, int z) {
        return new Location(this.world, x, y, z);
    }

    public Block atBlock(int x, int y, int z) {
        Block block = this.blocks.get(key(x, y, z));
        if(block == null) {
            throw new AssertionError("Unprepared block: " + key(x, y, z));
        }
        return block;
    }

    private static String key(int x, int y, int z) {
        return x + ":" + y + ":" + z;
    }
}
