package me.qiooip.lazarus.modules.foundore.support;

import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestFoundOreWorld {

    private final Map<String, Block> blocks = new HashMap<>();
    private final Set<String> ores = new HashSet<>();

    public Block blockAt(int x, int y, int z) {
        String key = x + "," + y + "," + z;
        return this.blocks.computeIfAbsent(key, ignored -> {
            Block block = mock(Block.class);
            when(block.getType()).thenAnswer(invocation -> this.ores.contains(key)
                ? Material.DIAMOND_ORE : Material.AIR);
            when(block.getRelative(anyInt(), anyInt(), anyInt())).thenAnswer(invocation ->
                this.blockAt(x + (Integer) invocation.getArgument(0),
                    y + (Integer) invocation.getArgument(1),
                    z + (Integer) invocation.getArgument(2)));
            return block;
        });
    }

    public Block setOre(int x, int y, int z) {
        this.ores.add(x + "," + y + "," + z);
        return this.blockAt(x, y, z);
    }

    public Block setAir(int x, int y, int z) {
        this.ores.remove(x + "," + y + "," + z);
        return this.blockAt(x, y, z);
    }
}
