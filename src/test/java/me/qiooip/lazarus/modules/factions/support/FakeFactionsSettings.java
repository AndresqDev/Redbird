package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.modules.factions.api.FactionsSettings;

public final class FakeFactionsSettings implements FactionsSettings {

    public int autoSaveMinutes = 30;
    public boolean showFactionInfoOnJoin;
    public double factionMinDtr = -6.5D;
    public int factionRenameCooldownSeconds = 30;
    public int stuckAllowedMovementRadiusSquared = 25;

    @Override
    public int autoSaveMinutes() {
        return this.autoSaveMinutes;
    }

    @Override
    public boolean showFactionInfoOnJoin() {
        return this.showFactionInfoOnJoin;
    }

    @Override
    public double factionMinDtr() {
        return this.factionMinDtr;
    }

    @Override
    public int factionRenameCooldownSeconds() {
        return this.factionRenameCooldownSeconds;
    }

    @Override
    public int stuckAllowedMovementRadiusSquared() {
        return this.stuckAllowedMovementRadiusSquared;
    }
}
