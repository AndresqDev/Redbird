package me.qiooip.lazarus.modules.timers.api;

public interface TimersFormatting {

    String formatTime(long millis, TimersTimeFormat format);

    String translateColors(String text);
}
