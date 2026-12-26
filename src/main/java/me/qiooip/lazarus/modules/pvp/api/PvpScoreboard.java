package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.ChatColor;

public interface PvpScoreboard {

    void addLine(ChatColor color);

    void add(String placeholder, String value);
}
