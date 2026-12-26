package me.qiooip.lazarus.modules.timers.api;

public interface TimersFile {

    TimersSection section(String name);

    TimersSection createSection(String name);

    int getInt(String path);

    void set(String path, Object value);

    void save();
}
