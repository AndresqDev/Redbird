package me.qiooip.lazarus.modules.staffcommands.api;

import org.bukkit.entity.Player;

import java.util.List;

public interface StaffUserdata {

    List<String> lastDeaths(Player player);

    List<String> lastKills(Player player);

    boolean setReclaimUsed(Player player, boolean used);

    void deleteAllUserdata();
}
