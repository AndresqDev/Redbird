package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.combattag.api.CombatTagSettings;

import java.util.List;

public final class LegacyCombatTagSettings implements CombatTagSettings {

    @Override
    public boolean disableEndEntry() {
        return Config.COMBAT_TAG_DISABLE_END_ENTRY;
    }

    @Override
    public boolean disableEnderchests() {
        return Config.COMBAT_TAG_DISABLE_ENDERCHESTS;
    }

    @Override
    public boolean placeBlocks() {
        return Config.COMBAT_TAG_PLACE_BLOCKS;
    }

    @Override
    public boolean breakBlocks() {
        return Config.COMBAT_TAG_BREAK_BLOCKS;
    }

    @Override
    public List<String> disabledCommands() {
        return Config.COMBAT_TAG_DISABLED_COMMANDS;
    }
}
