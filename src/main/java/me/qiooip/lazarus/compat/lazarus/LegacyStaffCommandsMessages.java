package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;

import java.util.List;

public final class LegacyStaffCommandsMessages implements StaffMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String commandsForPlayersOnly() {
        return Language.COMMANDS_FOR_PLAYERS_ONLY;
    }

    @Override
    public String commandsForConsoleOnly() {
        return Language.COMMANDS_FOR_CONSOLE_ONLY;
    }

    @Override
    public String commandsNoPermission() {
        return Language.COMMANDS_NO_PERMISSION;
    }

    @Override
    public String commandsPlayerNotOnline() {
        return Language.COMMANDS_PLAYER_NOT_ONLINE;
    }

    @Override
    public String commandsInvalidNumber() {
        return Language.COMMANDS_INVALID_NUMBER;
    }

    @Override
    public String commandsInvalidDuration() {
        return Language.COMMANDS_INVALID_DURATION;
    }

    @Override
    public String copyInventoryUsage() {
        return Language.COPY_INVENTORY_USAGE;
    }

    @Override
    public String copyInventoryCopied() {
        return Language.COPY_INVENTORY_COPIED;
    }

    @Override
    public List<String> customTimerUsage() {
        return Language.CUSTOM_TIMER_USAGE;
    }

    @Override
    public String customTimerNotRunning() {
        return Language.CUSTOM_TIMER_NOT_RUNNING;
    }

    @Override
    public String exitDoesntExist() {
        return Language.EXIT_DOESNT_EXIST;
    }

    @Override
    public String exitTeleported() {
        return Language.EXIT_TELEPORTED;
    }

    @Override
    public List<String> hardResetUsage() {
        return Language.HARD_RESET_COMMAND_USAGE;
    }

    @Override
    public String lagWorldFormat() {
        return Language.LAG_COMMAND_WORLD_FORMAT;
    }

    @Override
    public List<String> lagMessage() {
        return Language.LAG_COMMAND_MESSAGE;
    }

    @Override
    public String lastDeathsUsage() {
        return Language.LAST_DEATHS_USAGE;
    }

    @Override
    public String lastDeathsHeaderFormat() {
        return Language.LAST_DEATHS_HEADER_FORMAT;
    }

    @Override
    public String lastDeathsDeathMessageFormat() {
        return Language.LAST_DEATHS_DEATH_MESSAGE_FORMAT;
    }

    @Override
    public String lastDeathsNoDeathsYet() {
        return Language.LAST_DEATHS_NO_DEATHS_YET;
    }

    @Override
    public String lastKillsUsage() {
        return Language.LAST_KILLS_COMMAND_USAGE;
    }

    @Override
    public String lastKillsHeaderFormat() {
        return Language.LAST_KILLS_COMMAND_HEADER_FORMAT;
    }

    @Override
    public String lastKillsKillMessageFormat() {
        return Language.LAST_KILLS_COMMAND_KILL_MESSAGE_FORMAT;
    }

    @Override
    public String lastKillsNoKillsYet() {
        return Language.LAST_KILLS_COMMAND_NO_KILLS_YET;
    }

    @Override
    public String playtimeUsage() {
        return Language.PLAYTIME_COMMAND_USAGE;
    }

    @Override
    public String playtimeMessage() {
        return Language.PLAYTIME_COMMAND_MESSAGE;
    }

    @Override
    public List<String> saleUsage() {
        return Language.SALE_USAGE;
    }

    @Override
    public String saleStarted() {
        return Language.SALE_STARTED;
    }

    @Override
    public String saleStopped() {
        return Language.SALE_STOPPED;
    }

    @Override
    public String saleExceptionAlreadyRunning() {
        return Language.SALE_EXCEPTION_ALREADY_RUNNING;
    }

    @Override
    public String saleExceptionNotRunning() {
        return Language.SALE_EXCEPTION_NOT_RUNNING;
    }

    @Override
    public List<String> setExitUsage() {
        return Language.SET_EXIT_USAGE;
    }

    @Override
    public String setExitExitSet() {
        return Language.SET_EXIT_EXIT_SET;
    }

    @Override
    public String setReclaimUsage() {
        return Language.SET_RECLAIM_USAGE;
    }

    @Override
    public String setReclaimInvalidBoolean() {
        return Language.SET_RECLAIM_INVALID_BOOLEAN;
    }

    @Override
    public String setReclaimSetUsedMessage() {
        return Language.SET_RECLAIM_SET_USED_MESSAGE;
    }

    @Override
    public String setReclaimSetNotUsedMessage() {
        return Language.SET_RECLAIM_SET_NOT_USED_MESSAGE;
    }

    @Override
    public String setSlotsUsage() {
        return Language.SET_SLOTS_USAGE;
    }

    @Override
    public List<String> setSlotsMessage() {
        return Language.SET_SLOTS_MESSAGE;
    }

    @Override
    public List<String> setSpawnUsage() {
        return Language.SET_SPAWN_USAGE;
    }

    @Override
    public String setSpawnSpawnSet() {
        return Language.SET_SPAWN_SPAWN_SET;
    }

    @Override
    public String setSpawnNotInWorld() {
        return Language.SET_SPAWN_NOT_IN_WORLD;
    }

    @Override
    public String timerUsage() {
        return Language.TIMER_USAGE;
    }

    @Override
    public String timerNotChangeable() {
        return Language.TIMER_NOT_CHANGEABLE;
    }

    @Override
    public String timerChanged() {
        return Language.TIMER_CHANGED;
    }

    @Override
    public String timerChangedSender() {
        return Language.TIMER_CHANGED_SENDER;
    }

    @Override
    public String viewDistanceAlreadyRunning() {
        return Language.VIEW_DISTANCE_ALREADY_RUNNING;
    }

    @Override
    public String viewDistanceFinished() {
        return Language.VIEW_DISTANCE_FINISHED;
    }

    @Override
    public List<String> viewDistanceStarted() {
        return Language.VIEW_DISTANCE_STARTED;
    }

    @Override
    public List<String> viewDistanceUsage() {
        return Language.VIEW_DISTANCE_USAGE;
    }
}
