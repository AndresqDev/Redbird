package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownSetting;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRuleEntry;
import me.qiooip.lazarus.modules.lunarclient.api.LunarSettings;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypointSetting;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public final class LegacyLunarSettings implements LunarSettings {

    @Override
    public boolean cooldownsEnabled() {
        return Config.LUNAR_CLIENT_API_COOLDOWNS_ENABLED;
    }

    @Override
    public boolean forcedWaypointsEnabled() {
        return Config.LUNAR_CLIENT_API_FORCED_WAYPOINTS_ENABLED;
    }

    @Override
    public boolean teamViewEnabled() {
        return Config.LUNAR_CLIENT_API_TEAM_VIEW_ENABLED;
    }

    @Override
    public boolean staffModulesEnabled() {
        return Config.LUNAR_CLIENT_API_STAFF_MODULES_ENABLED;
    }

    @Override
    public List<String> forceDisabledMods() {
        return Config.LUNAR_CLIENT_FORCE_DISABLED_MODS;
    }

    @Override
    public List<LunarServerRuleEntry> serverRules() {
        ConfigurationSection section = Lazarus.getInstance().getConfig().getSection("SERVER_RULES");
        List<LunarServerRuleEntry> entries = new ArrayList<>();

        for(String key : section.getKeys(false)) {
            Object value = section.get(key);

            if(value instanceof String) {
                entries.add(new LunarServerRuleEntry(key, section.getString(key)));
            } else {
                entries.add(new LunarServerRuleEntry(key, section.getBoolean(key)));
            }
        }

        return entries;
    }

    @Override
    public List<LunarWaypointSetting> forcedWaypoints() {
        ConfigurationSection section = Lazarus.getInstance().getConfig().getSection("FORCED_WAYPOINTS");
        List<LunarWaypointSetting> entries = new ArrayList<>();

        for(String key : section.getKeys(false)) {
            entries.add(new LunarWaypointSetting(
                key,
                section.getString(key + ".NAME"),
                section.getString(key + ".COLOR"),
                section.getBoolean(key + ".FORCED")
            ));
        }

        return entries;
    }

    @Override
    public List<LunarCooldownSetting> cooldowns() {
        ConfigurationSection section = Lazarus.getInstance().getConfig().getSection("COOLDOWNS");
        List<LunarCooldownSetting> entries = new ArrayList<>();

        for(String key : section.getKeys(false)) {
            entries.add(new LunarCooldownSetting(
                key,
                section.getString(key + ".NAME"),
                section.getString(key + ".MATERIAL_ID")
            ));
        }

        return entries;
    }
}
