package me.qiooip.lazarus.modules.sotw.api;

public interface SotwTime {

    int parseSeconds(String value);

    String formatTime(int seconds);
}
