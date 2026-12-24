package me.qiooip.lazarus.modules.schedule.api;

import java.util.List;

public interface ScheduleMessages {

    String prefix();

    List<String> adminUsage();

    String message(ScheduleMessage message);

    void broadcast(String message, String permission);
}
