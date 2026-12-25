package me.qiooip.lazarus.modules.foundore.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyFoundOreBlocks;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.block.Block;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyFoundOreBlocksTest {

    @Test
    void markCheckAndUnmarkDelegateToLegacyMetadata() throws Exception {
        Field instance = Lazarus.class.getDeclaredField("instance");
        instance.setAccessible(true);
        Object oldInstance = instance.get(null);
        Field value = PlayerUtils.class.getDeclaredField("TRUE_METADATA_VALUE");
        value.setAccessible(true);
        Object oldValue = value.get(null);

        try {
            Lazarus plugin = mock(Lazarus.class);
            FixedMetadataValue metadata = new FixedMetadataValue(mock(Plugin.class), true);
            instance.set(null, plugin);
            value.set(null, metadata);
            Block block = mock(Block.class);
            LegacyFoundOreBlocks blocks = new LegacyFoundOreBlocks();

            blocks.mark(block);
            verify(block).setMetadata("foundOre", metadata);

            when(block.hasMetadata("foundOre")).thenReturn(true);
            assertTrue(blocks.isMarked(block));
            when(block.hasMetadata("foundOre")).thenReturn(false);
            assertFalse(blocks.isMarked(block));

            blocks.unmark(block);
            verify(block).removeMetadata("foundOre", plugin);
        } finally {
            instance.set(null, oldInstance);
            value.set(null, oldValue);
        }
    }
}
