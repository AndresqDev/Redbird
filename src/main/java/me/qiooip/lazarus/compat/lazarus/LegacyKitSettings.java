package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.kits.api.KitSettings;
import org.bukkit.configuration.ConfigurationSection;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LegacyKitSettings implements KitSettings {

    @Override
    public boolean kitmapModeEnabled() {
        return Config.KITMAP_MODE_ENABLED;
    }

    @Override
    public boolean firstJoinKitEnabled() {
        return Config.KITS_FIRST_JOIN_KIT_ENABLED;
    }

    @Override
    public String firstJoinKit() {
        return Config.KITS_FIRST_JOIN_KIT;
    }

    @Override
    public List<String> kitSignFormat() {
        return Config.KIT_SIGN_FORMAT;
    }

    @Override
    public Map<String, List<String>> kitSignFormatOverrides() {
        ConfigurationSection section = Lazarus.getInstance().getConfig()
            .getConfigurationSection("KITS.KIT_SIGN_FORMAT_OVERRIDES");

        Map<String, List<String>> overrides = new LinkedHashMap<>();

        section.getKeys(false).forEach(kitName -> overrides.put(kitName, section.getStringList(kitName)));

        return overrides;
    }
}
