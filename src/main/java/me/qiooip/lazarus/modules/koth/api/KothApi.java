package me.qiooip.lazarus.modules.koth.api;

import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public interface KothApi {

    List<KothData> getKoths();

    List<RunningKoth> getRunningKoths();

    KothData getKoth(String name);

    RunningKoth getRunningKoth(String name);

    RunningKoth getFirstRunningKoth();

    void createKoth(CommandSender sender, String name, int captime, Cuboid capzone);

    void deleteKoth(CommandSender sender, KothData koth);

    void startKoth(KothData koth);

    void startKoth(KothData koth, int time);

    void stopKoth(RunningKoth runningKoth);

    void stopAllKoths();

    boolean isMaxRunningKothsReached();

    void togglePlayerCapzone(Player player, boolean join);

    void listKoths(CommandSender sender);
}
