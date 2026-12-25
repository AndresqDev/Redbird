package me.qiooip.lazarus.modules.purge.api;

import org.bukkit.command.CommandSender;

public interface PurgeApi {

    boolean isActive();

    void startPrePurgeTask(CommandSender sender, int initialDelay, int purgeDuration);

    void startPurge(int delay);

    void stopPurge(CommandSender sender);
}
