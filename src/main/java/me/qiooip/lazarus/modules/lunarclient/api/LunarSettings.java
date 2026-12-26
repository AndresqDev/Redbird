package me.qiooip.lazarus.modules.lunarclient.api;

import java.util.List;

public interface LunarSettings {

    boolean cooldownsEnabled();

    boolean forcedWaypointsEnabled();

    boolean teamViewEnabled();

    boolean staffModulesEnabled();

    List<String> forceDisabledMods();

    List<LunarServerRuleEntry> serverRules();

    List<LunarWaypointSetting> forcedWaypoints();

    List<LunarCooldownSetting> cooldowns();
}
