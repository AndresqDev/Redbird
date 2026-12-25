package me.qiooip.lazarus.modules.killstreak.api;

import org.bukkit.entity.Player;

public interface KillstreakProfiles {

    int addKillstreak(Player player);

    int resetKillstreak(Player player);
}
