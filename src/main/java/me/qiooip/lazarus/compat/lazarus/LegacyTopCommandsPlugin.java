package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsPlugin;
import me.qiooip.lazarus.utils.Color;

public final class LegacyTopCommandsPlugin implements TopCommandsPlugin {

    @Override
    public String version() {
        return Lazarus.getInstance().getDescription().getVersion();
    }

    @Override
    public String color(String message) {
        return Color.translate(message);
    }

    @Override
    public void reloadConfigs() {
        Lazarus.getInstance().setConfig(new ConfigFile("config.yml"));
        Lazarus.getInstance().setLanguage(new ConfigFile("language.yml"));
        Lazarus.getInstance().setScoreboardFile(new ConfigFile("scoreboard.yml"));
        Lazarus.getInstance().setTabFile(new ConfigFile("tab.yml"));
        Lazarus.getInstance().setClassesFile(new ConfigFile("classes.yml"));
        Lazarus.getInstance().setLimitersFile(new ConfigFile("limiters.yml"));
        Lazarus.getInstance().setItemsFile(new ConfigFile("items.yml"));

        new Config();
        new Language();
    }
}
