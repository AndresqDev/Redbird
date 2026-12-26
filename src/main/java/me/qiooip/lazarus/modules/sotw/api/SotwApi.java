package me.qiooip.lazarus.modules.sotw.api;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public interface SotwApi {

    boolean isActive();

    boolean isPlayerSotwEnabled(Player player);

    boolean isUnderSotwProtection(Player player);

    void startSotwTimer(CommandSender sender, int time);

    void stopSotwTimer(CommandSender sender);

    void enableSotwForPlayer(Player player);

    void showSotwInvisiblePlayers();

    void toggleSotwInvisibility(CommandSender sender, Boolean hide);
}
