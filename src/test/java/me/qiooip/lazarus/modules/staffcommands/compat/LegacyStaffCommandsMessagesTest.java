package me.qiooip.lazarus.modules.staffcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsMessages;
import me.qiooip.lazarus.config.Language;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyStaffCommandsMessagesTest {

    private static final List<String> FIELDS = Arrays.asList(
        "PREFIX",
        "COMMANDS_FOR_PLAYERS_ONLY",
        "COMMANDS_FOR_CONSOLE_ONLY",
        "COMMANDS_NO_PERMISSION",
        "COMMANDS_PLAYER_NOT_ONLINE",
        "COMMANDS_INVALID_NUMBER",
        "COMMANDS_INVALID_DURATION",
        "COPY_INVENTORY_USAGE",
        "COPY_INVENTORY_COPIED",
        "CUSTOM_TIMER_USAGE",
        "CUSTOM_TIMER_NOT_RUNNING",
        "EXIT_DOESNT_EXIST",
        "EXIT_TELEPORTED",
        "HARD_RESET_COMMAND_USAGE",
        "LAG_COMMAND_WORLD_FORMAT",
        "LAG_COMMAND_MESSAGE",
        "LAST_DEATHS_USAGE",
        "LAST_DEATHS_HEADER_FORMAT",
        "LAST_DEATHS_DEATH_MESSAGE_FORMAT",
        "LAST_DEATHS_NO_DEATHS_YET",
        "LAST_KILLS_COMMAND_USAGE",
        "LAST_KILLS_COMMAND_HEADER_FORMAT",
        "LAST_KILLS_COMMAND_KILL_MESSAGE_FORMAT",
        "LAST_KILLS_COMMAND_NO_KILLS_YET",
        "PLAYTIME_COMMAND_USAGE",
        "PLAYTIME_COMMAND_MESSAGE",
        "SALE_USAGE",
        "SALE_STARTED",
        "SALE_STOPPED",
        "SALE_EXCEPTION_ALREADY_RUNNING",
        "SALE_EXCEPTION_NOT_RUNNING",
        "SET_EXIT_USAGE",
        "SET_EXIT_EXIT_SET",
        "SET_RECLAIM_USAGE",
        "SET_RECLAIM_INVALID_BOOLEAN",
        "SET_RECLAIM_SET_USED_MESSAGE",
        "SET_RECLAIM_SET_NOT_USED_MESSAGE",
        "SET_SLOTS_USAGE",
        "SET_SLOTS_MESSAGE",
        "SET_SPAWN_USAGE",
        "SET_SPAWN_SPAWN_SET",
        "SET_SPAWN_NOT_IN_WORLD",
        "TIMER_USAGE",
        "TIMER_NOT_CHANGEABLE",
        "TIMER_CHANGED",
        "TIMER_CHANGED_SENDER",
        "VIEW_DISTANCE_ALREADY_RUNNING",
        "VIEW_DISTANCE_FINISHED",
        "VIEW_DISTANCE_STARTED",
        "VIEW_DISTANCE_USAGE");

    @Test
    void everyMessageGetterReadsItsLiveLanguageField() throws Exception {
        Map<String, Object> previous = new HashMap<>();
        try {
            for(String fieldName : FIELDS) {
                Field field = Language.class.getDeclaredField(fieldName);
                field.setAccessible(true);
                previous.put(fieldName, field.get(null));
                if(field.getType() == List.class) {
                    field.set(null, Collections.singletonList("V_" + fieldName));
                } else {
                    field.set(null, "V_" + fieldName);
                }
            }
            LegacyStaffCommandsMessages messages = new LegacyStaffCommandsMessages();

            assertEquals("V_PREFIX", messages.prefix());
            assertEquals("V_COMMANDS_FOR_PLAYERS_ONLY", messages.commandsForPlayersOnly());
            assertEquals("V_COMMANDS_FOR_CONSOLE_ONLY", messages.commandsForConsoleOnly());
            assertEquals("V_COMMANDS_NO_PERMISSION", messages.commandsNoPermission());
            assertEquals("V_COMMANDS_PLAYER_NOT_ONLINE", messages.commandsPlayerNotOnline());
            assertEquals("V_COMMANDS_INVALID_NUMBER", messages.commandsInvalidNumber());
            assertEquals("V_COMMANDS_INVALID_DURATION", messages.commandsInvalidDuration());
            assertEquals("V_COPY_INVENTORY_USAGE", messages.copyInventoryUsage());
            assertEquals("V_COPY_INVENTORY_COPIED", messages.copyInventoryCopied());
            assertEquals("V_CUSTOM_TIMER_USAGE", messages.customTimerUsage().get(0));
            assertEquals("V_CUSTOM_TIMER_NOT_RUNNING", messages.customTimerNotRunning());
            assertEquals("V_EXIT_DOESNT_EXIST", messages.exitDoesntExist());
            assertEquals("V_EXIT_TELEPORTED", messages.exitTeleported());
            assertEquals("V_HARD_RESET_COMMAND_USAGE", messages.hardResetUsage().get(0));
            assertEquals("V_LAG_COMMAND_WORLD_FORMAT", messages.lagWorldFormat());
            assertEquals("V_LAG_COMMAND_MESSAGE", messages.lagMessage().get(0));
            assertEquals("V_LAST_DEATHS_USAGE", messages.lastDeathsUsage());
            assertEquals("V_LAST_DEATHS_HEADER_FORMAT", messages.lastDeathsHeaderFormat());
            assertEquals("V_LAST_DEATHS_DEATH_MESSAGE_FORMAT", messages.lastDeathsDeathMessageFormat());
            assertEquals("V_LAST_DEATHS_NO_DEATHS_YET", messages.lastDeathsNoDeathsYet());
            assertEquals("V_LAST_KILLS_COMMAND_USAGE", messages.lastKillsUsage());
            assertEquals("V_LAST_KILLS_COMMAND_HEADER_FORMAT", messages.lastKillsHeaderFormat());
            assertEquals("V_LAST_KILLS_COMMAND_KILL_MESSAGE_FORMAT", messages.lastKillsKillMessageFormat());
            assertEquals("V_LAST_KILLS_COMMAND_NO_KILLS_YET", messages.lastKillsNoKillsYet());
            assertEquals("V_PLAYTIME_COMMAND_USAGE", messages.playtimeUsage());
            assertEquals("V_PLAYTIME_COMMAND_MESSAGE", messages.playtimeMessage());
            assertEquals("V_SALE_USAGE", messages.saleUsage().get(0));
            assertEquals("V_SALE_STARTED", messages.saleStarted());
            assertEquals("V_SALE_STOPPED", messages.saleStopped());
            assertEquals("V_SALE_EXCEPTION_ALREADY_RUNNING", messages.saleExceptionAlreadyRunning());
            assertEquals("V_SALE_EXCEPTION_NOT_RUNNING", messages.saleExceptionNotRunning());
            assertEquals("V_SET_EXIT_USAGE", messages.setExitUsage().get(0));
            assertEquals("V_SET_EXIT_EXIT_SET", messages.setExitExitSet());
            assertEquals("V_SET_RECLAIM_USAGE", messages.setReclaimUsage());
            assertEquals("V_SET_RECLAIM_INVALID_BOOLEAN", messages.setReclaimInvalidBoolean());
            assertEquals("V_SET_RECLAIM_SET_USED_MESSAGE", messages.setReclaimSetUsedMessage());
            assertEquals("V_SET_RECLAIM_SET_NOT_USED_MESSAGE", messages.setReclaimSetNotUsedMessage());
            assertEquals("V_SET_SLOTS_USAGE", messages.setSlotsUsage());
            assertEquals("V_SET_SLOTS_MESSAGE", messages.setSlotsMessage().get(0));
            assertEquals("V_SET_SPAWN_USAGE", messages.setSpawnUsage().get(0));
            assertEquals("V_SET_SPAWN_SPAWN_SET", messages.setSpawnSpawnSet());
            assertEquals("V_SET_SPAWN_NOT_IN_WORLD", messages.setSpawnNotInWorld());
            assertEquals("V_TIMER_USAGE", messages.timerUsage());
            assertEquals("V_TIMER_NOT_CHANGEABLE", messages.timerNotChangeable());
            assertEquals("V_TIMER_CHANGED", messages.timerChanged());
            assertEquals("V_TIMER_CHANGED_SENDER", messages.timerChangedSender());
            assertEquals("V_VIEW_DISTANCE_ALREADY_RUNNING", messages.viewDistanceAlreadyRunning());
            assertEquals("V_VIEW_DISTANCE_FINISHED", messages.viewDistanceFinished());
            assertEquals("V_VIEW_DISTANCE_STARTED", messages.viewDistanceStarted().get(0));
            assertEquals("V_VIEW_DISTANCE_USAGE", messages.viewDistanceUsage().get(0));

            Language.PREFIX = "changed";
            assertEquals("changed", messages.prefix());
            List<String> changedList = Collections.singletonList("changed-list");
            Language.SALE_USAGE = changedList;
            assertSame(changedList, messages.saleUsage());
        } finally {
            for(String fieldName : FIELDS) {
                Field field = Language.class.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(null, previous.get(fieldName));
            }
        }
    }
}
