package me.qiooip.lazarus.modules.schedule.domain;

public final class ScheduleText {

    private ScheduleText() {
    }

    public static String capitalize(String string) {
        return String.valueOf(string.charAt(0)).toUpperCase() + string.substring(1);
    }

    public static boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch(NumberFormatException e) {
            return false;
        }
    }

    public static boolean isTimeValid(String value) {
        if(value.contains(":")) {
            String[] time = value.split(":");
            if(!isInteger(time[0]) || !isInteger(time[1])) return false;

            int hours = Integer.parseInt(time[0]);
            int minutes = Integer.parseInt(time[1]);

            return hours >= 0 && hours < 24 && minutes >= 0 && minutes < 60;
        } else {
            if(!isInteger(value)) return false;

            int hours = Integer.parseInt(value);
            return hours >= 0 && hours < 24;
        }
    }

    public static String normalizeTime(String time) {
        return time.contains(":") ? time : time + ":00";
    }

    public static String formatMillis(long millis) {
        String value = "";

        int days = (int) (millis / 86400000L);
        if(days > 0) {
            millis -= (long) days * 86400000L;
            value += days + "d ";
        }

        int hours = (int) (millis / 3600000L);
        if(hours > 0) {
            millis -= (long) hours * 3600000L;
            value += hours + "h ";
        }

        int minutes = (int) (millis / 60000L);
        if(minutes > 0) {
            millis -= (long) minutes * 60000L;
            value += minutes + "m ";
        }

        int seconds = (int) (millis / 1000L);
        if(seconds > 0) {
            value += seconds + "s";
        }

        return value.isEmpty() ? "0s" : value.trim();
    }
}
