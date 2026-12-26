package me.qiooip.lazarus.modules.timers.api;

import org.bukkit.entity.Player;

public interface TimersGames {

    boolean eotwActive();

    void startEotw(int delay);

    boolean isPlayerSotwEnabled(Player player);

    void showSotwInvisiblePlayers();

    void startPurge(int purgeDuration);
}
