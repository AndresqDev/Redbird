package me.qiooip.lazarus.modules.schedule.domain;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleCalendarTest {

    @Test
    void createEntryUsesLegacyDayOfMonthAdjustments() {
        LocalDateTime leapCurrent = LocalDateTime.of(2024, 2, 29, 12, 0);

        ScheduleEntry monday = ScheduleCalendar.createEntry(1, "Koth", "10:30", DayOfWeek.MONDAY, leapCurrent);
        assertEquals(1, monday.getId());
        assertEquals("Koth", monday.getName());
        assertEquals("10:30", monday.getTimeString());
        assertEquals(LocalDateTime.of(2024, 2, 26, 10, 30), monday.getTime());

        ScheduleEntry sunday = ScheduleCalendar.createEntry(2, "DTC", "0:00", DayOfWeek.SUNDAY, leapCurrent);
        assertEquals(LocalDateTime.of(2024, 2, 25, 0, 0), sunday.getTime());

        ScheduleEntry underflow = ScheduleCalendar.createEntry(3, "Conquest", "23:59", DayOfWeek.MONDAY,
            LocalDateTime.of(2026, 1, 1, 10, 0));
        assertEquals(LocalDateTime.of(2026, 1, 5, 23, 59), underflow.getTime());

        ScheduleEntry overflow = ScheduleCalendar.createEntry(4, "EnderDragon", "11:00", DayOfWeek.SUNDAY,
            LocalDateTime.of(2026, 1, 31, 10, 0));
        assertEquals(LocalDateTime.of(2026, 1, 25, 11, 0), overflow.getTime());
    }

    @Test
    void createEntrySameDayKeepsCurrentDay() {
        LocalDateTime current = LocalDateTime.of(2026, 12, 24, 10, 0);

        ScheduleEntry entry = ScheduleCalendar.createEntry(1, "Koth", "12:15", DayOfWeek.THURSDAY, current);

        assertEquals(LocalDateTime.of(2026, 12, 24, 12, 15), entry.getTime());
    }

    @Test
    void advancePastAndSortAddsWeeksAcrossMonthAndLeapBoundaries() {
        LocalDateTime current = LocalDateTime.of(2024, 2, 29, 12, 0);
        ScheduleEntry sunday = new ScheduleEntry(1, "First", "10:00", LocalDateTime.of(2024, 2, 25, 10, 0));
        ScheduleEntry monday = new ScheduleEntry(2, "Second", "10:00", LocalDateTime.of(2024, 2, 26, 10, 0));
        List<ScheduleEntry> schedules = new ArrayList<>(Arrays.asList(sunday, monday));

        ScheduleCalendar.advancePastAndSort(schedules, current);

        assertEquals(LocalDateTime.of(2024, 3, 3, 10, 0), sunday.getTime());
        assertEquals(LocalDateTime.of(2024, 3, 4, 10, 0), monday.getTime());
        assertEquals(Arrays.asList(sunday, monday), schedules);

        ScheduleEntry january = new ScheduleEntry(1, "Wrap", "10:00", LocalDateTime.of(2026, 1, 25, 10, 0));
        List<ScheduleEntry> wrapped = new ArrayList<>();
        wrapped.add(january);
        ScheduleCalendar.advancePastAndSort(wrapped, LocalDateTime.of(2026, 1, 31, 10, 0));
        assertEquals(LocalDateTime.of(2026, 2, 1, 10, 0), january.getTime());
    }

    @Test
    void advancePastAndSortAdvancesManyWeeksAndSortsByTime() {
        LocalDateTime current = LocalDateTime.of(2026, 12, 24, 10, 0);
        ScheduleEntry old = new ScheduleEntry(1, "Old", "09:00", LocalDateTime.of(2020, 1, 1, 9, 0));
        ScheduleEntry future = new ScheduleEntry(2, "Future", "10:00", LocalDateTime.of(2027, 1, 1, 10, 0));
        List<ScheduleEntry> schedules = new ArrayList<>(Arrays.asList(old, future));

        ScheduleCalendar.advancePastAndSort(schedules, current);

        assertFalse(old.getTime().isBefore(current));
        assertEquals(DayOfWeek.WEDNESDAY, old.getTime().getDayOfWeek());
        assertTrue(old.getTime().minusDays(7).isBefore(current));
        assertEquals(9, old.getTime().getHour());
        assertEquals(0, old.getTime().getMinute());
        assertEquals(0, old.getTime().getSecond());
        assertEquals(Arrays.asList(old, future), schedules);
    }

    @Test
    void byDayFiltersByTimeDayOfWeekInListOrder() {
        ScheduleEntry thursdayLate = new ScheduleEntry(1, "A", "12:00", LocalDateTime.of(2026, 12, 24, 12, 0));
        ScheduleEntry friday = new ScheduleEntry(2, "B", "10:00", LocalDateTime.of(2026, 12, 25, 10, 0));
        ScheduleEntry thursdayEarly = new ScheduleEntry(3, "C", "08:00", LocalDateTime.of(2026, 12, 24, 8, 0));
        List<ScheduleEntry> schedules = Arrays.asList(thursdayLate, friday, thursdayEarly);

        assertEquals(Arrays.asList(thursdayLate, thursdayEarly),
            ScheduleCalendar.byDay(schedules, DayOfWeek.THURSDAY));
        assertEquals(Arrays.asList(friday), ScheduleCalendar.byDay(schedules, DayOfWeek.FRIDAY));
        assertTrue(ScheduleCalendar.byDay(schedules, DayOfWeek.MONDAY).isEmpty());
    }
}
