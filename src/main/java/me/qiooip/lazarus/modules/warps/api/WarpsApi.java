package me.qiooip.lazarus.modules.warps.api;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;

import java.util.Set;

public interface WarpsApi {

    Location getWarp(String name);

    boolean addWarp(String name, Location location);

    boolean deleteWarp(String name);

    void listWarps(CommandSender sender);

    Set<String> getWarpNames();
}
