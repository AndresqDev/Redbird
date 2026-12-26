package me.qiooip.lazarus.modules.timers.api;

import java.util.List;

public interface TimersSection {

    List<String> keys();

    long getLong(String key);

    void set(String key, Object value);
}
