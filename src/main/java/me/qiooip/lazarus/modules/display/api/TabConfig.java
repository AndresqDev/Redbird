package me.qiooip.lazarus.modules.display.api;

import java.util.List;

public interface TabConfig {

    List<String> list(String path);

    Section section(String path);

    interface Section {

        boolean getBoolean(String path);

        int getInt(String path);

        String getString(String path);

        List<String> getStringList(String path);
    }
}
