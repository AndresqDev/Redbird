package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvp.api.PvpConfigFiles;
import org.bukkit.configuration.ConfigurationSection;

public final class LegacyPvpConfigFiles implements PvpConfigFiles {

    @Override
    public ConfigurationSection abilities() {
        return Lazarus.getInstance().getAbilitiesFile();
    }

    @Override
    public ConfigurationSection classes() {
        return Lazarus.getInstance().getClassesFile();
    }
}
