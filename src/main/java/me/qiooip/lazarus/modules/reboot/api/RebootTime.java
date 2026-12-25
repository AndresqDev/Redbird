package me.qiooip.lazarus.modules.reboot.api;

public interface RebootTime {

    int parseSeconds(String value);

    String formatDurationWords(long millis);

    String formatScoreboard(int seconds);
}
