package me.qiooip.lazarus.modules.eotw.api;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public interface EotwTimers {

    boolean isEotwTimerActive();

    void activateEotwTimer(CommandSender sender, int delay);

    void cancelEotwTimer();

    boolean isPvpProtectionActive(Player player);

    void cancelPvpProtection(Player player);

    void cancelDtrRegen();

    void startDtrRegen();
}
