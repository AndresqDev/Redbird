package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownSetting;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRuleEntry;
import me.qiooip.lazarus.modules.lunarclient.api.LunarSettings;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypointSetting;

import java.util.ArrayList;
import java.util.List;

public final class FakeLunarSettings implements LunarSettings {

    public boolean cooldownsEnabled = true;
    public boolean forcedWaypointsEnabled = true;
    public boolean teamViewEnabled = true;
    public boolean staffModulesEnabled = true;
    public List<String> forceDisabledMods = new ArrayList<>();
    public List<LunarServerRuleEntry> serverRules = new ArrayList<>();
    public List<LunarWaypointSetting> forcedWaypoints = new ArrayList<>();
    public List<LunarCooldownSetting> cooldowns = new ArrayList<>();
    public int cooldownFlagCalls;
    public int waypointFlagCalls;
    public int teamViewFlagCalls;
    public int staffFlagCalls;
    public int forceModsCalls;
    public final List<String> calls = new ArrayList<>();

    @Override
    public boolean cooldownsEnabled() {
        this.cooldownFlagCalls++;
        this.calls.add("cooldowns-enabled");
        return this.cooldownsEnabled;
    }

    @Override
    public boolean forcedWaypointsEnabled() {
        this.waypointFlagCalls++;
        this.calls.add("waypoints-enabled");
        return this.forcedWaypointsEnabled;
    }

    @Override
    public boolean teamViewEnabled() {
        this.teamViewFlagCalls++;
        this.calls.add("teamview-enabled");
        return this.teamViewEnabled;
    }

    @Override
    public boolean staffModulesEnabled() {
        this.staffFlagCalls++;
        return this.staffModulesEnabled;
    }

    @Override
    public List<String> forceDisabledMods() {
        this.forceModsCalls++;
        this.calls.add("force-mods");
        return this.forceDisabledMods;
    }

    @Override
    public List<LunarServerRuleEntry> serverRules() {
        this.calls.add("server-rules");
        return this.serverRules;
    }

    @Override
    public List<LunarWaypointSetting> forcedWaypoints() {
        this.calls.add("forced-waypoints");
        return this.forcedWaypoints;
    }

    @Override
    public List<LunarCooldownSetting> cooldowns() {
        this.calls.add("cooldowns");
        return this.cooldowns;
    }
}
