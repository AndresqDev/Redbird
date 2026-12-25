package me.qiooip.lazarus.modules.signelevator.support;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBlockWorld {

    private final World world;
    private final Map<String, Material> materials = new HashMap<>();
    private final Map<String, Block> blocks = new HashMap<>();

    public TestBlockWorld(int maxHeight) {
        this.world = mock(World.class);
        when(this.world.getMaxHeight()).thenReturn(maxHeight);
        when(this.world.getBlockAt(anyInt(), anyInt(), anyInt())).thenAnswer(invocation ->
            this.blockAt(invocation.getArgument(0), invocation.getArgument(1),
                invocation.getArgument(2)));
        when(this.world.getBlockAt(any(Location.class))).thenAnswer(invocation -> {
            Location location = invocation.getArgument(0);
            return this.blockAt(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        });
    }

    public World world() {
        return this.world;
    }

    public void set(int x, int y, int z, Material material) {
        this.materials.put(key(x, y, z), material);
    }

    public Block blockAt(int x, int y, int z) {
        return this.blocks.computeIfAbsent(key(x, y, z), ignored -> this.createBlock(x, y, z));
    }

    private Block createBlock(int x, int y, int z) {
        Block block = mock(Block.class);
        when(block.getType()).thenAnswer(invocation ->
            this.materials.getOrDefault(key(x, y, z), Material.AIR));
        when(block.getRelative(org.mockito.ArgumentMatchers.any(BlockFace.class)))
            .thenAnswer(invocation -> {
                BlockFace face = invocation.getArgument(0);
                return this.blockAt(x + face.getModX(), y + face.getModY(), z + face.getModZ());
            });
        when(block.getRelative(org.mockito.ArgumentMatchers.any(BlockFace.class), anyInt()))
            .thenAnswer(invocation -> {
                BlockFace face = invocation.getArgument(0);
                int distance = invocation.getArgument(1);
                return this.blockAt(x + face.getModX() * distance,
                    y + face.getModY() * distance, z + face.getModZ() * distance);
            });
        return block;
    }

    private static String key(int x, int y, int z) {
        return x + ":" + y + ":" + z;
    }
}
