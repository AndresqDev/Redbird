package me.qiooip.lazarus.modules.schedule.support;

import me.qiooip.lazarus.modules.schedule.api.ScheduleMessage;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;

public final class ScheduleTestSupport {

    public static final Instant NOW = Instant.parse("2026-12-24T10:00:00Z");
    public static final LocalDateTime NOW_LOCAL = LocalDateTime.of(2026, 12, 24, 10, 0);

    private ScheduleTestSupport() {
    }

    public static FakeScheduleMessages messages() {
        FakeScheduleMessages messages = new FakeScheduleMessages();
        messages.prefix = "P";
        messages.adminUsage = new ArrayList<>(Arrays.asList("u1", "u2"));
        messages.put(ScheduleMessage.COMMAND_HEADER, "H");
        messages.put(ScheduleMessage.COMMAND_FOOTER, "F");
        messages.put(ScheduleMessage.UPCOMING_EVENTS_FORMAT, "U <id> <event> <time>");
        messages.put(ScheduleMessage.CLEAR_NO_SCHEDULES, "CLEAR_EMPTY");
        messages.put(ScheduleMessage.CLEAR_CLEARED, "CLEARED <player>");
        messages.put(ScheduleMessage.CREATE_USAGE, "CREATE_USAGE");
        messages.put(ScheduleMessage.CREATE_CREATED, "CREATED <id>");
        messages.put(ScheduleMessage.CREATE_EVENT_DOESNT_EXIST, "NOEVENT <name>");
        messages.put(ScheduleMessage.CREATE_INCORRECT_DAY_FORMAT, "BADDAY");
        messages.put(ScheduleMessage.CREATE_INCORRECT_TIME_FORMAT, "BADTIME");
        messages.put(ScheduleMessage.DELETE_USAGE, "DELETE_USAGE");
        messages.put(ScheduleMessage.DELETE_DOESNT_EXIST, "NOID <id>");
        messages.put(ScheduleMessage.DELETE_DELETED, "DELETED <id>");
        messages.put(ScheduleMessage.LIST_NO_SCHEDULES, "LIST_EMPTY");
        messages.put(ScheduleMessage.LIST_CURRENT_TIME, "NOW: ");
        messages.put(ScheduleMessage.LIST_DAY_FORMAT, "DAY <day>");
        messages.put(ScheduleMessage.LIST_TITLE, "TITLE");
        messages.put(ScheduleMessage.LIST_PLAYER_FORMAT, "P <event> <time>");
        messages.put(ScheduleMessage.LIST_ADMIN_FORMAT, "A <id> <event> <time>");
        messages.put(ScheduleMessage.COMMANDS_COMMAND_NOT_FOUND, "NOTFOUND <command>");
        messages.put(ScheduleMessage.COMMANDS_FOR_PLAYERS_ONLY, "PLAYERS");
        messages.put(ScheduleMessage.COMMANDS_NO_PERMISSION, "NOPERM");
        messages.put(ScheduleMessage.COMMANDS_INVALID_NUMBER, "INVALIDNUM");
        return messages;
    }

    public static FakeScheduleSettings settings() {
        return new FakeScheduleSettings();
    }

    public static Clock fixed() {
        return Clock.fixed(NOW, ZoneOffset.UTC);
    }

    public static ScheduleEntry entry(int id, String name, String timeString, LocalDateTime time) {
        return new ScheduleEntry(id, name, timeString, time);
    }
}
