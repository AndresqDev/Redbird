package me.qiooip.lazarus.modules.disabledblocks.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDisabledBlocksSettings;
import me.qiooip.lazarus.config.Config;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyDisabledBlocksSettingsTest {

    @Test
    void readsLiveDisabledBlockSet() {
        Set<Material> old = Config.DISABLED_BLOCK_PLACEMENT;
        try {
            Config.DISABLED_BLOCK_PLACEMENT = EnumSet.of(Material.COMMAND);
            LegacyDisabledBlocksSettings settings = new LegacyDisabledBlocksSettings();
            assertTrue(settings.isDisabled(Material.COMMAND));
            assertFalse(settings.isDisabled(Material.STONE));

            Config.DISABLED_BLOCK_PLACEMENT = EnumSet.of(Material.BEDROCK);
            assertFalse(settings.isDisabled(Material.COMMAND));
            assertTrue(settings.isDisabled(Material.BEDROCK));
        } finally {
            Config.DISABLED_BLOCK_PLACEMENT = old;
        }
    }
}
