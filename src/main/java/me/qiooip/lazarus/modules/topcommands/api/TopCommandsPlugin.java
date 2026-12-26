package me.qiooip.lazarus.modules.topcommands.api;

public interface TopCommandsPlugin {

    String version();

    String color(String message);

    void reloadConfigs();
}
