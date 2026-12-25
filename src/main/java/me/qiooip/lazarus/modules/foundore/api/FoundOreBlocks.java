package me.qiooip.lazarus.modules.foundore.api;

import org.bukkit.block.Block;

public interface FoundOreBlocks {

    void mark(Block block);

    boolean isMarked(Block block);

    void unmark(Block block);
}
