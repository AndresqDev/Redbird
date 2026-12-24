package me.qiooip.lazarus.modules.schedule.domain;

import java.time.LocalDateTime;

public final class ScheduleEntry {

    private int id;
    private String name;
    private String timeString;
    private LocalDateTime time;

    public ScheduleEntry() {
    }

    public ScheduleEntry(int id, String name, String timeString, LocalDateTime time) {
        this.id = id;
        this.name = name;
        this.timeString = timeString;
        this.time = time;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTimeString() {
        return this.timeString;
    }

    public void setTimeString(String timeString) {
        this.timeString = timeString;
    }

    public LocalDateTime getTime() {
        return this.time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }
}
