package me.qiooip.lazarus.modules.foundore.support;

import me.qiooip.lazarus.modules.foundore.api.FoundOreBlocks;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class FakeFoundOreBlocks implements FoundOreBlocks {

    public final Set<Block> marked = Collections.newSetFromMap(new IdentityHashMap<>());
    public final List<Block> markedCalls = new ArrayList<>();
    public final List<Block> unmarkedCalls = new ArrayList<>();

    @Override
    public void mark(Block block) {
        this.marked.add(block);
        this.markedCalls.add(block);
    }

    @Override
    public boolean isMarked(Block block) {
        return this.marked.contains(block);
    }

    @Override
    public void unmark(Block block) {
        this.marked.remove(block);
        this.unmarkedCalls.add(block);
    }

    public void reset() {
        this.marked.clear();
        this.markedCalls.clear();
        this.unmarkedCalls.clear();
    }
}
