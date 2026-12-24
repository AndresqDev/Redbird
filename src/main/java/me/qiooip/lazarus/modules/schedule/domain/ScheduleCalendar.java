package me.qiooip.lazarus.modules.schedule.domain;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class ScheduleCalendar {

    private ScheduleCalendar() {
    }

    public static LocalDateTime now(Clock clock, ZoneId zoneId) {
        return LocalDateTime.ofInstant(clock.instant(), zoneId);
    }

    public static ScheduleEntry createEntry(int id, String name, String time, DayOfWeek day, LocalDateTime current) {
        String[] timeArray = time.split(":");
        int dayOfMonth = current.getDayOfMonth() + (day.getValue() - current.getDayOfWeek().getValue());

        dayOfMonth = dayOfMonth < 1 ? dayOfMonth + 7 : dayOfMonth > current.getMonth()
            .length(Year.isLeap(current.getYear())) ? dayOfMonth - 7 : dayOfMonth;

        int hours = Integer.parseInt(timeArray[0]);
        int minutes = Integer.parseInt(timeArray[1]);

        return new ScheduleEntry(id, name, time,
            LocalDateTime.of(current.getYear(), current.getMonth(), dayOfMonth, hours, minutes));
    }

    public static void advancePastAndSort(List<ScheduleEntry> schedules, LocalDateTime current) {
        for (ScheduleEntry schedule : schedules) {
            while (schedule.getTime().isBefore(current)) {
                schedule.setTime(schedule.getTime().plusDays(7));
            }
        }
        schedules.sort(Comparator.comparing(ScheduleEntry::getTime));
    }

    public static List<ScheduleEntry> byDay(List<ScheduleEntry> schedules, DayOfWeek day) {
        return schedules.stream()
            .filter(schedule -> schedule.getTime().getDayOfWeek() == day)
            .collect(Collectors.toList());
    }
}
