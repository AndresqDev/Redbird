package me.qiooip.lazarus.modules.pvp.domain;

import org.apache.commons.lang.time.DurationFormatUtils;

public final class TextFormat {

    private TextFormat() {
    }

    public static String formatDurationWords(long millis) {
        return DurationFormatUtils.formatDurationWords(millis, true, true);
    }

    public static int parseSeconds(String value) {
        if(isInteger(value)) return Math.abs(Integer.parseInt(value));
        if(value.equalsIgnoreCase("0s")) return 0;

        value = value.toLowerCase();
        int seconds = 0;

        for(TimeUnit unit : TimeUnit.values()) {
            if(!value.contains(unit.character)) continue;

            String[] split = value.split(unit.character);
            if(!isInteger(split[0])) continue;

            seconds += Math.abs(Integer.parseInt(split[0])) * unit.seconds;
            if(split.length > 1) value = split[1];
        }

        return seconds == 0 ? -1 : seconds;
    }

    public static boolean isInteger(String value) {
        if(value == null || value.isEmpty()) return false;

        try {
            Integer.parseInt(value);
            return true;
        } catch(NumberFormatException exception) {
            return false;
        }
    }

    public enum TimeUnit {
        DAY("d", 86400),
        HOUR("h", 3600),
        MINUTE("m", 60),
        SECOND("s", 1);

        private final String character;
        private final int seconds;

        TimeUnit(String character, int seconds) {
            this.character = character;
            this.seconds = seconds;
        }

        public String character() {
            return this.character;
        }

        public int seconds() {
            return this.seconds;
        }
    }
}
