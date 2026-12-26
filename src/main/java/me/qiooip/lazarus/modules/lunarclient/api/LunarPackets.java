package me.qiooip.lazarus.modules.lunarclient.api;

import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

public interface LunarPackets {

    void sendServerRule(Player player, LunarServerRule rule, String value);

    void sendServerRule(Player player, LunarServerRule rule, boolean value);

    void sendModSettings(Player player, LunarModSettings settings);

    void giveAllStaffModules(Player player);

    void disableAllStaffModules(Player player);

    void sendWaypoint(Player player, LunarWaypoint waypoint);

    void removeWaypoint(Player player, LunarWaypoint waypoint);

    void sendCooldown(Player player, String name, int durationSeconds, Material material);

    void clearCooldown(Player player, String name, Material material);

    void sendTeammates(Player player, Map<UUID, Map<String, Double>> positions);
}
