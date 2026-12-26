package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.timers.api.TimersFile;
import me.qiooip.lazarus.modules.timers.api.TimersSection;
import org.bukkit.configuration.ConfigurationSection;

public final class LegacyTimersFile implements TimersFile {

    private final ConfigFile configFile;

    public LegacyTimersFile(ConfigFile configFile) {
        this.configFile = configFile;
    }

    public ConfigFile configFile() {
        return this.configFile;
    }

    @Override
    public TimersSection section(String name) {
        ConfigurationSection section = this.configFile.getSection(name);
        return section == null ? null : new LegacyTimersSection(section);
    }

    @Override
    public TimersSection createSection(String name) {
        return new LegacyTimersSection(this.configFile.createSection(name));
    }

    @Override
    public int getInt(String path) {
        return this.configFile.getInt(path);
    }

    @Override
    public void set(String path, Object value) {
        this.configFile.set(path, value);
    }

    @Override
    public void save() {
        this.configFile.save();
    }
}
