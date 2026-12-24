package me.qiooip.lazarus.modules.schedule.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyScheduleEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyScheduleMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyScheduleSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.games.schedule.ScheduleData;
import me.qiooip.lazarus.games.schedule.event.ScheduleClearEvent;
import me.qiooip.lazarus.games.schedule.event.ScheduleCreateEvent;
import me.qiooip.lazarus.games.schedule.event.ScheduleDeleteEvent;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessage;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;
import me.qiooip.lazarus.modules.schedule.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.schedule.support.TestBukkitServer;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyScheduleAdaptersTest {

    @Test
    void scheduleMessagesReadCurrentLanguageFieldsAndMapEveryKey() {
        String oldPrefix = Language.SCHEDULE_PREFIX;
        String oldHeader = Language.SCHEDULE_COMMAND_HEADER;
        String oldFooter = Language.SCHEDULE_COMMAND_FOOTER;
        String oldUpcoming = Language.SCHEDULE_UPCOMING_EVENTS_FORMAT;
        String oldClearNo = Language.SCHEDULE_CLEAR_NO_SCHEDULES;
        String oldClearCleared = Language.SCHEDULE_CLEAR_CLEARED;
        String oldCreateUsage = Language.SCHEDULE_CREATE_USAGE;
        String oldCreateCreated = Language.SCHEDULE_CREATE_CREATED;
        String oldCreateEvent = Language.SCHEDULE_CREATE_EVENT_DOESNT_EXIST;
        String oldCreateDay = Language.SCHEDULE_CREATE_INCORRECT_DAY_FORMAT;
        String oldCreateTime = Language.SCHEDULE_CREATE_INCORRECT_TIME_FORMAT;
        String oldDeleteUsage = Language.SCHEDULE_DELETE_USAGE;
        String oldDeleteMissing = Language.SCHEDULE_DELETE_DOESNT_EXIST;
        String oldDeleteDeleted = Language.SCHEDULE_DELETE_DELETED;
        String oldListEmpty = Language.SCHEDULE_LIST_NO_SCHEDULES;
        String oldListCurrent = Language.SCHEDULE_LIST_CURRENT_TIME;
        String oldListDay = Language.SCHEDULE_LIST_DAY_FORMAT;
        String oldListTitle = Language.SCHEDULE_LIST_TITLE;
        String oldListPlayer = Language.SCHEDULE_LIST_PLAYER_FORMAT;
        String oldListAdmin = Language.SCHEDULE_LIST_ADMIN_FORMAT;
        String oldCommandNotFound = Language.COMMANDS_COMMAND_NOT_FOUND;
        String oldPlayersOnly = Language.COMMANDS_FOR_PLAYERS_ONLY;
        String oldNoPermission = Language.COMMANDS_NO_PERMISSION;
        String oldInvalidNumber = Language.COMMANDS_INVALID_NUMBER;
        List<String> oldAdminUsage = Language.SCHEDULE_COMMAND_USAGE_ADMIN;

        try {
            Language.SCHEDULE_PREFIX = "&aP";
            Language.SCHEDULE_COMMAND_HEADER = "h";
            Language.SCHEDULE_COMMAND_FOOTER = "f";
            Language.SCHEDULE_UPCOMING_EVENTS_FORMAT = "u";
            Language.SCHEDULE_CLEAR_NO_SCHEDULES = "cn";
            Language.SCHEDULE_CLEAR_CLEARED = "cc";
            Language.SCHEDULE_CREATE_USAGE = "cu";
            Language.SCHEDULE_CREATE_CREATED = "ccr";
            Language.SCHEDULE_CREATE_EVENT_DOESNT_EXIST = "ce";
            Language.SCHEDULE_CREATE_INCORRECT_DAY_FORMAT = "cd";
            Language.SCHEDULE_CREATE_INCORRECT_TIME_FORMAT = "ct";
            Language.SCHEDULE_DELETE_USAGE = "du";
            Language.SCHEDULE_DELETE_DOESNT_EXIST = "dm";
            Language.SCHEDULE_DELETE_DELETED = "dd";
            Language.SCHEDULE_LIST_NO_SCHEDULES = "ln";
            Language.SCHEDULE_LIST_CURRENT_TIME = "lc";
            Language.SCHEDULE_LIST_DAY_FORMAT = "ld";
            Language.SCHEDULE_LIST_TITLE = "lt";
            Language.SCHEDULE_LIST_PLAYER_FORMAT = "lp";
            Language.SCHEDULE_LIST_ADMIN_FORMAT = "la";
            Language.COMMANDS_COMMAND_NOT_FOUND = "nf";
            Language.COMMANDS_FOR_PLAYERS_ONLY = "po";
            Language.COMMANDS_NO_PERMISSION = "np";
            Language.COMMANDS_INVALID_NUMBER = "in";
            Language.SCHEDULE_COMMAND_USAGE_ADMIN = Arrays.asList("a1", "a2");

            LegacyScheduleMessages messages = new LegacyScheduleMessages();
            assertEquals("&aP", messages.prefix());
            assertEquals("h", messages.message(ScheduleMessage.COMMAND_HEADER));
            assertEquals("f", messages.message(ScheduleMessage.COMMAND_FOOTER));
            assertEquals("u", messages.message(ScheduleMessage.UPCOMING_EVENTS_FORMAT));
            assertEquals("cn", messages.message(ScheduleMessage.CLEAR_NO_SCHEDULES));
            assertEquals("cc", messages.message(ScheduleMessage.CLEAR_CLEARED));
            assertEquals("cu", messages.message(ScheduleMessage.CREATE_USAGE));
            assertEquals("ccr", messages.message(ScheduleMessage.CREATE_CREATED));
            assertEquals("ce", messages.message(ScheduleMessage.CREATE_EVENT_DOESNT_EXIST));
            assertEquals("cd", messages.message(ScheduleMessage.CREATE_INCORRECT_DAY_FORMAT));
            assertEquals("ct", messages.message(ScheduleMessage.CREATE_INCORRECT_TIME_FORMAT));
            assertEquals("du", messages.message(ScheduleMessage.DELETE_USAGE));
            assertEquals("dm", messages.message(ScheduleMessage.DELETE_DOESNT_EXIST));
            assertEquals("dd", messages.message(ScheduleMessage.DELETE_DELETED));
            assertEquals("ln", messages.message(ScheduleMessage.LIST_NO_SCHEDULES));
            assertEquals("lc", messages.message(ScheduleMessage.LIST_CURRENT_TIME));
            assertEquals("ld", messages.message(ScheduleMessage.LIST_DAY_FORMAT));
            assertEquals("lt", messages.message(ScheduleMessage.LIST_TITLE));
            assertEquals("lp", messages.message(ScheduleMessage.LIST_PLAYER_FORMAT));
            assertEquals("la", messages.message(ScheduleMessage.LIST_ADMIN_FORMAT));
            assertEquals("nf", messages.message(ScheduleMessage.COMMANDS_COMMAND_NOT_FOUND));
            assertEquals("po", messages.message(ScheduleMessage.COMMANDS_FOR_PLAYERS_ONLY));
            assertEquals("np", messages.message(ScheduleMessage.COMMANDS_NO_PERMISSION));
            assertEquals("in", messages.message(ScheduleMessage.COMMANDS_INVALID_NUMBER));
            assertEquals(Arrays.asList("a1", "a2"), messages.adminUsage());

            Language.SCHEDULE_PREFIX = "&dChanged";
            Language.SCHEDULE_CREATE_CREATED = "changed";
            Language.SCHEDULE_COMMAND_USAGE_ADMIN = Arrays.asList("b1");
            assertEquals("&dChanged", messages.prefix());
            assertEquals("changed", messages.message(ScheduleMessage.CREATE_CREATED));
            assertEquals(Arrays.asList("b1"), messages.adminUsage());

            for(ScheduleMessage message : ScheduleMessage.values()) {
                messages.message(message);
            }
        } finally {
            Language.SCHEDULE_PREFIX = oldPrefix;
            Language.SCHEDULE_COMMAND_HEADER = oldHeader;
            Language.SCHEDULE_COMMAND_FOOTER = oldFooter;
            Language.SCHEDULE_UPCOMING_EVENTS_FORMAT = oldUpcoming;
            Language.SCHEDULE_CLEAR_NO_SCHEDULES = oldClearNo;
            Language.SCHEDULE_CLEAR_CLEARED = oldClearCleared;
            Language.SCHEDULE_CREATE_USAGE = oldCreateUsage;
            Language.SCHEDULE_CREATE_CREATED = oldCreateCreated;
            Language.SCHEDULE_CREATE_EVENT_DOESNT_EXIST = oldCreateEvent;
            Language.SCHEDULE_CREATE_INCORRECT_DAY_FORMAT = oldCreateDay;
            Language.SCHEDULE_CREATE_INCORRECT_TIME_FORMAT = oldCreateTime;
            Language.SCHEDULE_DELETE_USAGE = oldDeleteUsage;
            Language.SCHEDULE_DELETE_DOESNT_EXIST = oldDeleteMissing;
            Language.SCHEDULE_DELETE_DELETED = oldDeleteDeleted;
            Language.SCHEDULE_LIST_NO_SCHEDULES = oldListEmpty;
            Language.SCHEDULE_LIST_CURRENT_TIME = oldListCurrent;
            Language.SCHEDULE_LIST_DAY_FORMAT = oldListDay;
            Language.SCHEDULE_LIST_TITLE = oldListTitle;
            Language.SCHEDULE_LIST_PLAYER_FORMAT = oldListPlayer;
            Language.SCHEDULE_LIST_ADMIN_FORMAT = oldListAdmin;
            Language.COMMANDS_COMMAND_NOT_FOUND = oldCommandNotFound;
            Language.COMMANDS_FOR_PLAYERS_ONLY = oldPlayersOnly;
            Language.COMMANDS_NO_PERMISSION = oldNoPermission;
            Language.COMMANDS_INVALID_NUMBER = oldInvalidNumber;
            Language.SCHEDULE_COMMAND_USAGE_ADMIN = oldAdminUsage;
        }
    }

    @Test
    void scheduleSettingsReadCurrentConfigFields() {
        TimeZone oldZone = Config.TIMEZONE;
        String oldFormat = Config.DATE_FORMAT;
        int oldAmount = Config.SCHEDULE_LIST_EVENT_AMOUNT;
        int oldBreaks = Config.DTC_CORE_BREAKS;

        try {
            Config.TIMEZONE = TimeZone.getTimeZone("Europe/Madrid");
            Config.DATE_FORMAT = "dd/MM/yyyy";
            Config.SCHEDULE_LIST_EVENT_AMOUNT = 3;
            Config.DTC_CORE_BREAKS = 7;

            LegacyScheduleSettings settings = new LegacyScheduleSettings();
            assertEquals(ZoneId.of("Europe/Madrid"), settings.zoneId());
            assertEquals("dd/MM/yyyy", settings.dateFormat());
            assertEquals(3, settings.scheduleListEventAmount());
            assertEquals(7, settings.dtcCoreBreaks());

            Config.TIMEZONE = TimeZone.getTimeZone("UTC");
            Config.DATE_FORMAT = "yyyy-MM-dd";
            Config.SCHEDULE_LIST_EVENT_AMOUNT = 9;
            Config.DTC_CORE_BREAKS = 2;

            assertEquals(ZoneId.of("UTC"), settings.zoneId());
            assertEquals("yyyy-MM-dd", settings.dateFormat());
            assertEquals(9, settings.scheduleListEventAmount());
            assertEquals(2, settings.dtcCoreBreaks());
        } finally {
            Config.TIMEZONE = oldZone;
            Config.DATE_FORMAT = oldFormat;
            Config.SCHEDULE_LIST_EVENT_AMOUNT = oldAmount;
            Config.DTC_CORE_BREAKS = oldBreaks;
        }
    }

    @Test
    void scheduleEventsMapEntryToLegacyScheduleDataAndPublishEvents() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            RecordingListenerRegistrar registrar = new RecordingListenerRegistrar();
            LegacyScheduleEvents events = new LegacyScheduleEvents(registrar);
            ScheduleEntry entry = new ScheduleEntry(7, "Koth", "12:30", LocalDateTime.of(2026, 12, 24, 12, 30));

            events.fireCreate(entry);

            assertEquals(1, server.events().size());
            assertTrue(server.events().get(0) instanceof ScheduleCreateEvent);
            ScheduleData created = ((ScheduleCreateEvent) server.events().get(0)).getSchedule();
            assertEquals(7, created.getId());
            assertEquals("Koth", created.getName());
            assertEquals("12:30", created.getTimeString());
            assertEquals(LocalDateTime.of(2026, 12, 24, 12, 30), created.getTime());

            events.fireDelete(entry);
            assertEquals(2, server.events().size());
            assertTrue(server.events().get(1) instanceof ScheduleDeleteEvent);
            ScheduleData deleted = ((ScheduleDeleteEvent) server.events().get(1)).getSchedule();
            assertEquals(7, deleted.getId());
            assertEquals("Koth", deleted.getName());
            assertEquals("12:30", deleted.getTimeString());
            assertEquals(LocalDateTime.of(2026, 12, 24, 12, 30), deleted.getTime());

            events.fireClear();
            assertEquals(3, server.events().size());
            assertTrue(server.events().get(2) instanceof ScheduleClearEvent);

            int[] changes = {0};
            events.bind(() -> changes[0]++);
            assertEquals(1, registrar.registered.size());
            assertSame(events, registrar.registered.get(0));
            events.onScheduleCreate((ScheduleCreateEvent) server.events().get(0));
            assertEquals(1, changes[0]);
            events.onScheduleDelete((ScheduleDeleteEvent) server.events().get(1));
            assertEquals(2, changes[0]);
            events.onScheduleClear((ScheduleClearEvent) server.events().get(2));
            assertEquals(3, changes[0]);

            events.unbind();
            assertEquals(1, registrar.unregistered.size());
            assertSame(events, registrar.unregistered.get(0));
            events.onScheduleCreate((ScheduleCreateEvent) server.events().get(0));
            assertEquals(3, changes[0]);
        }
    }
}
