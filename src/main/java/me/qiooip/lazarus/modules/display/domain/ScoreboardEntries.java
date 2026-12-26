package me.qiooip.lazarus.modules.display.domain;

public final class ScoreboardEntries {

    private ScoreboardEntries() {
    }

    public static ScoreboardEntry create(String value, String time) {
        if(time.length() > 16) {
            time = time.substring(0, 16);
        }

        if(value.length() <= 16) {
            return new ScoreboardEntry("", value, time);
        } else if(value.length() <= 32) {
            return new ScoreboardEntry(value.substring(0, value.length() - 16),
                value.substring(value.length() - 16), time);
        }

        value = value.substring(value.length() - 32);
        return new ScoreboardEntry(value.substring(0, 16), value.substring(16, 32), time);
    }
}
