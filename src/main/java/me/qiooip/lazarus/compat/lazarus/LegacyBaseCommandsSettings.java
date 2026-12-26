package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsSettings;

import java.util.List;

public final class LegacyBaseCommandsSettings implements BaseCommandsSettings {

    @Override
    public boolean combatTagDisableEnderchests() {
        return Config.COMBAT_TAG_DISABLE_ENDERCHESTS;
    }

    @Override
    public int renameMaxLength() {
        return Config.RENAME_MAX_LENGTH;
    }

    @Override
    public List<String> renameBlacklistedWords() {
        return Config.RENAME_BLACKLISTED_WORDS;
    }

    @Override
    public boolean kitmapModeEnabled() {
        return Config.KITMAP_MODE_ENABLED;
    }

    @Override
    public boolean kitmapKillstreakEnabled() {
        return Config.KITMAP_KILLSTREAK_ENABLED;
    }
}
