package me.qiooip.lazarus.modules.king.api;

import org.bukkit.entity.Player;

public interface KingApi {

    boolean isActive();

    void startKillTheKing(Player kingPlayer);

    void stopKillTheKing(boolean death);

    String getKingName();

    String getKingWorld();

    String getKingLocation();

    String getKingLocationString();

    String getTimeLasted();
}
