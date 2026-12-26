package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.display.api.TabConfig;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public final class LegacyTabConfig implements TabConfig {

    private final ConfigFile file;

    public LegacyTabConfig(ConfigFile file) {
        this.file = file;
    }

    @Override
    public List<String> list(String path) {
        return this.file.getStringList(path);
    }

    @Override
    public Section section(String path) {
        return new LegacyTabSection(this.file.getSection(path));
    }

    private static final class LegacyTabSection implements Section {

        private final ConfigurationSection section;

        private LegacyTabSection(ConfigurationSection section) {
            this.section = section;
        }

        @Override
        public boolean getBoolean(String path) {
            return this.section.getBoolean(path);
        }

        @Override
        public int getInt(String path) {
            return this.section.getInt(path);
        }

        @Override
        public String getString(String path) {
            return this.section.getString(path);
        }

        @Override
        public List<String> getStringList(String path) {
            return this.section.getStringList(path);
        }
    }
}
