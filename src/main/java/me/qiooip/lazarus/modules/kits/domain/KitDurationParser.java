package me.qiooip.lazarus.modules.kits.domain;

import java.util.concurrent.TimeUnit;

public final class KitDurationParser {

    private KitDurationParser() {
    }

    public static boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException error) {
            return false;
        }
    }

    public static Integer tryParseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException error) {
            return null;
        }
    }

    public static int parseSeconds(String value) {
        if (isInteger(value)) return Math.abs(Integer.parseInt(value));
        if (value.equalsIgnoreCase("0s")) return 0;

        value = value.toLowerCase();
        int seconds = 0;

        for (TimeFormat format : TimeFormat.values()) {
            if (!value.contains(format.timeChar)) continue;

            String[] split = value.split(format.timeChar);
            if (!isInteger(split[0])) continue;

            seconds += Math.abs(Integer.parseInt(split[0])) * format.seconds;
            if (split.length > 1) value = split[1];
        }

        return seconds == 0 ? -1 : seconds;
    }

    private enum TimeFormat {
        DAY("d", TimeUnit.DAYS.toSeconds(1L)),
        HOUR("h", TimeUnit.HOURS.toSeconds(1L)),
        MINUTE("m", TimeUnit.MINUTES.toSeconds(1L)),
        SECOND("s", 1L);

        private final String timeChar;
        private final long seconds;

        TimeFormat(String timeChar, long seconds) {
            this.timeChar = timeChar;
            this.seconds = seconds;
        }
    }
}
