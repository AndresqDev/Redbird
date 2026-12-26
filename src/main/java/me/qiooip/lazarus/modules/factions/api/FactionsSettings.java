package me.qiooip.lazarus.modules.factions.api;

public interface FactionsSettings {

    int autoSaveMinutes();

    boolean showFactionInfoOnJoin();

    double factionMinDtr();

    int factionRenameCooldownSeconds();

    int stuckAllowedMovementRadiusSquared();
}
