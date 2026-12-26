package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.timers.api.TimersSection;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public final class LegacyTimersSection implements TimersSection {

    private final ConfigurationSection section;

    public LegacyTimersSection(ConfigurationSection section) {
        this.section = section;
    }

    @Override
    public List<String> keys() {
        return new ArrayList<>(this.section.getKeys(false));
    }

    @Override
    public long getLong(String key) {
        return this.section.getLong(key);
    }

    @Override
    public void set(String key, Object value) {
        this.section.set(key, value);
    }
}
