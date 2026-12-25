package me.qiooip.lazarus.modules.koth.api;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;

public interface KothFormatter {

    String formatRunning(RunningKoth koth, String message);

    String formatKoth(KothData koth, String message);

    String formatDuration(int seconds);

    int parseSeconds(String value);

    boolean isInteger(String value);
}
