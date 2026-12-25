package me.qiooip.lazarus.modules.conquest.api;

import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public interface ConquestApi {

    ConquestData getConquest();

    RunningConquest getRunningConquest();

    boolean isActive();

    void startConquest(CommandSender sender);

    void stopConquest(boolean serverStop);

    void togglePlayerCapzone(Player player, boolean join);

    void onDeath(Player player);
}
