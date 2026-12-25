package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.foundore.api.FoundOreBlocks;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.block.Block;

public final class LegacyFoundOreBlocks implements FoundOreBlocks {

    @Override
    public void mark(Block block) {
        block.setMetadata("foundOre", PlayerUtils.TRUE_METADATA_VALUE);
    }

    @Override
    public boolean isMarked(Block block) {
        return block.hasMetadata("foundOre");
    }

    @Override
    public void unmark(Block block) {
        block.removeMetadata("foundOre", Lazarus.getInstance());
    }
}
