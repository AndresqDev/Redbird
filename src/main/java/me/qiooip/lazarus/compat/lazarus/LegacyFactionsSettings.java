package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.factions.api.FactionsSettings;

public final class LegacyFactionsSettings implements FactionsSettings {

    @Override
    public int autoSaveMinutes() {
        return Config.FACTIONS_AUTO_SAVE;
    }

    @Override
    public boolean showFactionInfoOnJoin() {
        return Config.SHOW_FACTION_INFO_ON_JOIN;
    }

    @Override
    public double factionMinDtr() {
        return Config.FACTION_MIN_DTR;
    }

    @Override
    public int factionRenameCooldownSeconds() {
        return Config.FACTION_RENAME_COOLDOWN;
    }

    @Override
    public int stuckAllowedMovementRadiusSquared() {
        return Config.FACTION_STUCK_ALLOWED_MOVEMENT_RADIUS;
    }
}
