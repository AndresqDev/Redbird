package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarModSettings;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPackets;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRule;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypoint;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeLunarPackets implements LunarPackets {

    public final List<ServerRuleCall> serverRules = new ArrayList<>();
    public final List<ModSettingsCall> modSettings = new ArrayList<>();
    public final List<Player> staffEnabled = new ArrayList<>();
    public final List<Player> staffDisabled = new ArrayList<>();
    public final List<WaypointCall> waypoints = new ArrayList<>();
    public final List<CooldownCall> cooldowns = new ArrayList<>();
    public final List<TeammatesCall> teammates = new ArrayList<>();

    @Override
    public void sendServerRule(Player player, LunarServerRule rule, String value) {
        this.serverRules.add(new ServerRuleCall(player, rule, true, value, false));
    }

    @Override
    public void sendServerRule(Player player, LunarServerRule rule, boolean value) {
        this.serverRules.add(new ServerRuleCall(player, rule, false, null, value));
    }

    @Override
    public void sendModSettings(Player player, LunarModSettings settings) {
        this.modSettings.add(new ModSettingsCall(player, settings));
    }

    @Override
    public void giveAllStaffModules(Player player) {
        this.staffEnabled.add(player);
    }

    @Override
    public void disableAllStaffModules(Player player) {
        this.staffDisabled.add(player);
    }

    @Override
    public void sendWaypoint(Player player, LunarWaypoint waypoint) {
        this.waypoints.add(new WaypointCall(player, waypoint, true));
    }

    @Override
    public void removeWaypoint(Player player, LunarWaypoint waypoint) {
        this.waypoints.add(new WaypointCall(player, waypoint, false));
    }

    @Override
    public void sendCooldown(Player player, String name, int durationSeconds, Material material) {
        this.cooldowns.add(new CooldownCall(player, name, durationSeconds, material, true));
    }

    @Override
    public void clearCooldown(Player player, String name, Material material) {
        this.cooldowns.add(new CooldownCall(player, name, 1, material, false));
    }

    @Override
    public void sendTeammates(Player player, Map<UUID, Map<String, Double>> positions) {
        this.teammates.add(new TeammatesCall(player, positions));
    }

    public void clear() {
        this.serverRules.clear();
        this.modSettings.clear();
        this.staffEnabled.clear();
        this.staffDisabled.clear();
        this.waypoints.clear();
        this.cooldowns.clear();
        this.teammates.clear();
    }

    public static final class ServerRuleCall {

        public final Player player;
        public final LunarServerRule rule;
        public final boolean string;
        public final String stringValue;
        public final boolean booleanValue;

        private ServerRuleCall(Player player, LunarServerRule rule, boolean string,
            String stringValue, boolean booleanValue) {
            this.player = player;
            this.rule = rule;
            this.string = string;
            this.stringValue = stringValue;
            this.booleanValue = booleanValue;
        }
    }

    public static final class ModSettingsCall {

        public final Player player;
        public final LunarModSettings settings;

        private ModSettingsCall(Player player, LunarModSettings settings) {
            this.player = player;
            this.settings = settings;
        }
    }

    public static final class WaypointCall {

        public final Player player;
        public final LunarWaypoint waypoint;
        public final boolean add;

        private WaypointCall(Player player, LunarWaypoint waypoint, boolean add) {
            this.player = player;
            this.waypoint = waypoint;
            this.add = add;
        }
    }

    public static final class CooldownCall {

        public final Player player;
        public final String name;
        public final int duration;
        public final Material material;
        public final boolean add;

        private CooldownCall(Player player, String name, int duration, Material material, boolean add) {
            this.player = player;
            this.name = name;
            this.duration = duration;
            this.material = material;
            this.add = add;
        }
    }

    public static final class TeammatesCall {

        public final Player player;
        public final Map<UUID, Map<String, Double>> positions;

        private TeammatesCall(Player player, Map<UUID, Map<String, Double>> positions) {
            this.player = player;
            this.positions = positions;
        }
    }
}
