package me.qiooip.lazarus.modules.staffcommands.api;

public interface StaffReset {

    void log(String message);

    void deletePlayerFactionClaims();

    void deleteAllPlayerFactions();

    void resetPlayerFactionPoints();

    void deleteAllDeathbans();

    void deleteAllLeaderboards();

    void deleteAllTimers();
}
