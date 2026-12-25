package me.qiooip.lazarus.modules.minecartelevator.support;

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

public final class TestElevatorGrid {

    private final World world;
    private final Map<String, Block> blocks = new HashMap<>();
    private final int maxHeight;

    public TestElevatorGrid(int maxHeight) {
        this.maxHeight = maxHeight;
        this.world = mock(World.class);
        when(this.world.getMaxHeight()).thenReturn(maxHeight);
        when(this.world.getBlockAt(anyInt(), anyInt(), anyInt())).thenAnswer(invocation -> {
            Block block = this.blocks.get(key(invocation.getArgument(0),
                invocation.getArgument(1), invocation.getArgument(2)));
            if(block == null) {
                throw new AssertionError("Unprepared block");
            }
            return block;
        });
        when(this.world.getBlockAt(any(Location.class))).thenAnswer(invocation -> {
            Location location = invocation.getArgument(0);
            Block block = this.blocks.get(key(location.getBlockX(),
                location.getBlockY(), location.getBlockZ()));
            if(block == null) {
                throw new AssertionError("Unprepared block");
            }
            return block;
        });
        this.prepareAll();
    }

    private void prepareAll() {
        for(int y = 0; y < this.maxHeight + 3; y++) {
            final int level = y;
            Block block = mock(Block.class);
            String key = key(0, level, 0);
            this.blocks.put(key, block);
            when(block.getType()).thenReturn(Material.AIR);
            when(block.getRelative(any(BlockFace.class))).thenAnswer(invocation -> {
                BlockFace face = invocation.getArgument(0);
                return this.blocks.get(key(face.getModX(), level + face.getModY(), face.getModZ()));
            });
            when(block.getRelative(any(BlockFace.class), org.mockito.ArgumentMatchers.anyInt()))
                .thenAnswer(invocation -> {
                    BlockFace face = invocation.getArgument(0);
                    int amount = invocation.getArgument(1);
                    return this.blocks.get(key(face.getModX() * amount,
                        level + face.getModY() * amount, face.getModZ() * amount));
                });
        }
    }

    public void set(int y, Material type) {
        when(this.blocks.get(key(0, y, 0)).getType()).thenReturn(type);
    }

    public Location location(double y) {
        return new Location(this.world, 0.5, y, 0.5);
    }

    private static String key(int x, int y, int z) {
        return x + ":" + y + ":" + z;
    }
}
