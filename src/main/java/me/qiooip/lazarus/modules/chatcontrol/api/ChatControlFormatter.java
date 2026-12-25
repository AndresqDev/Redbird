package me.qiooip.lazarus.modules.chatcontrol.api;

public interface ChatControlFormatter {

    int parseSeconds(String value);

    String formatDurationWords(long millis);
}
