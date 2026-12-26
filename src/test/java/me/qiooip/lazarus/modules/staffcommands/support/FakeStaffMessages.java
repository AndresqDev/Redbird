package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;

import java.util.Arrays;
import java.util.List;

public final class FakeStaffMessages implements StaffMessages {

    public String prefix = "P:";
    public String commandsForPlayersOnly = "PLAYERS_ONLY";
    public String commandsForConsoleOnly = "CONSOLE_ONLY";
    public String commandsNoPermission = "NO_PERMISSION";
    public String commandsPlayerNotOnline = "NOT_ONLINE:<player>";
    public String commandsInvalidNumber = "INVALID_NUMBER";
    public String commandsInvalidDuration = "INVALID_DURATION";
    public String copyInventoryUsage = "COPY_USAGE";
    public String copyInventoryCopied = "COPIED:<player>";
    public List<String> customTimerUsage = Arrays.asList("CT_USAGE_1", "CT_USAGE_2");
    public String customTimerNotRunning = "CT_NOT_RUNNING:<name>";
    public String exitDoesntExist = "EXIT_MISSING:<world>";
    public String exitTeleported = "EXIT_TP:<world>";
    public List<String> hardResetUsage = Arrays.asList("HR_USAGE_1", "HR_USAGE_2");
    public String lagWorldFormat = "W:<world>:<loaded_chunks>:<entities>";
    public List<String> lagMessage = Arrays.asList("LAG:<tps>:<uptime>:<max_memory>:<allocated_memory>:<free_memory>:<worlds>");
    public String lastDeathsUsage = "LAST_DEATHS_USAGE";
    public String lastDeathsHeaderFormat = "LAST_DEATHS_HEADER:<player>";
    public String lastDeathsDeathMessageFormat = "LAST_DEATHS_ENTRY:<deathMessage>";
    public String lastDeathsNoDeathsYet = "LAST_DEATHS_EMPTY:<player>";
    public String lastKillsUsage = "LAST_KILLS_USAGE";
    public String lastKillsHeaderFormat = "LAST_KILLS_HEADER:<player>";
    public String lastKillsKillMessageFormat = "LAST_KILLS_ENTRY:<killMessage>";
    public String lastKillsNoKillsYet = "LAST_KILLS_EMPTY:<player>";
    public String playtimeUsage = "PLAYTIME_USAGE";
    public String playtimeMessage = "PLAYTIME:<time>:<player>";
    public List<String> saleUsage = Arrays.asList("SALE_USAGE_1", "SALE_USAGE_2");
    public String saleStarted = "SALE_STARTED:<type>:<time>";
    public String saleStopped = "SALE_STOPPED:<type>:<player>";
    public String saleExceptionAlreadyRunning = "SALE_RUNNING:<type>";
    public String saleExceptionNotRunning = "SALE_NOT_RUNNING:<type>";
    public List<String> setExitUsage = Arrays.asList("SET_EXIT_USAGE_1", "SET_EXIT_USAGE_2");
    public String setExitExitSet = "SET_EXIT:<worldName>:<world>:<x>:<y>:<z>";
    public String setReclaimUsage = "SET_RECLAIM_USAGE";
    public String setReclaimInvalidBoolean = "SET_RECLAIM_INVALID";
    public String setReclaimSetUsedMessage = "RECLAIM_USED:<player>";
    public String setReclaimSetNotUsedMessage = "RECLAIM_NOT_USED:<player>";
    public String setSlotsUsage = "SET_SLOTS_USAGE";
    public List<String> setSlotsMessage = Arrays.asList("SLOTS_1:<number>:<player>", "SLOTS_2:<number>");
    public List<String> setSpawnUsage = Arrays.asList("SET_SPAWN_USAGE_1", "SET_SPAWN_USAGE_2");
    public String setSpawnSpawnSet = "SET_SPAWN:<world>:<x>:<y>:<z>";
    public String setSpawnNotInWorld = "SET_SPAWN_WORLD:<world>";
    public String timerUsage = "TIMER_USAGE";
    public String timerNotChangeable = "TIMER_NOT_CHANGEABLE";
    public String timerChanged = "TIMER_CHANGED:<timer>:<time>:<sender>";
    public String timerChangedSender = "TIMER_CHANGED_SENDER:<player>:<timer>:<time>";
    public String viewDistanceAlreadyRunning = "VD_RUNNING";
    public String viewDistanceFinished = "VD_FINISHED";
    public List<String> viewDistanceStarted = Arrays.asList("VD_STARTED:<seconds>", "VD_STARTED_2");
    public List<String> viewDistanceUsage = Arrays.asList("VD_USAGE:<chunks>", "VD_USAGE_2");

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String commandsForPlayersOnly() {
        return this.commandsForPlayersOnly;
    }

    @Override
    public String commandsForConsoleOnly() {
        return this.commandsForConsoleOnly;
    }

    @Override
    public String commandsNoPermission() {
        return this.commandsNoPermission;
    }

    @Override
    public String commandsPlayerNotOnline() {
        return this.commandsPlayerNotOnline;
    }

    @Override
    public String commandsInvalidNumber() {
        return this.commandsInvalidNumber;
    }

    @Override
    public String commandsInvalidDuration() {
        return this.commandsInvalidDuration;
    }

    @Override
    public String copyInventoryUsage() {
        return this.copyInventoryUsage;
    }

    @Override
    public String copyInventoryCopied() {
        return this.copyInventoryCopied;
    }

    @Override
    public List<String> customTimerUsage() {
        return this.customTimerUsage;
    }

    @Override
    public String customTimerNotRunning() {
        return this.customTimerNotRunning;
    }

    @Override
    public String exitDoesntExist() {
        return this.exitDoesntExist;
    }

    @Override
    public String exitTeleported() {
        return this.exitTeleported;
    }

    @Override
    public List<String> hardResetUsage() {
        return this.hardResetUsage;
    }

    @Override
    public String lagWorldFormat() {
        return this.lagWorldFormat;
    }

    @Override
    public List<String> lagMessage() {
        return this.lagMessage;
    }

    @Override
    public String lastDeathsUsage() {
        return this.lastDeathsUsage;
    }

    @Override
    public String lastDeathsHeaderFormat() {
        return this.lastDeathsHeaderFormat;
    }

    @Override
    public String lastDeathsDeathMessageFormat() {
        return this.lastDeathsDeathMessageFormat;
    }

    @Override
    public String lastDeathsNoDeathsYet() {
        return this.lastDeathsNoDeathsYet;
    }

    @Override
    public String lastKillsUsage() {
        return this.lastKillsUsage;
    }

    @Override
    public String lastKillsHeaderFormat() {
        return this.lastKillsHeaderFormat;
    }

    @Override
    public String lastKillsKillMessageFormat() {
        return this.lastKillsKillMessageFormat;
    }

    @Override
    public String lastKillsNoKillsYet() {
        return this.lastKillsNoKillsYet;
    }

    @Override
    public String playtimeUsage() {
        return this.playtimeUsage;
    }

    @Override
    public String playtimeMessage() {
        return this.playtimeMessage;
    }

    @Override
    public List<String> saleUsage() {
        return this.saleUsage;
    }

    @Override
    public String saleStarted() {
        return this.saleStarted;
    }

    @Override
    public String saleStopped() {
        return this.saleStopped;
    }

    @Override
    public String saleExceptionAlreadyRunning() {
        return this.saleExceptionAlreadyRunning;
    }

    @Override
    public String saleExceptionNotRunning() {
        return this.saleExceptionNotRunning;
    }

    @Override
    public List<String> setExitUsage() {
        return this.setExitUsage;
    }

    @Override
    public String setExitExitSet() {
        return this.setExitExitSet;
    }

    @Override
    public String setReclaimUsage() {
        return this.setReclaimUsage;
    }

    @Override
    public String setReclaimInvalidBoolean() {
        return this.setReclaimInvalidBoolean;
    }

    @Override
    public String setReclaimSetUsedMessage() {
        return this.setReclaimSetUsedMessage;
    }

    @Override
    public String setReclaimSetNotUsedMessage() {
        return this.setReclaimSetNotUsedMessage;
    }

    @Override
    public String setSlotsUsage() {
        return this.setSlotsUsage;
    }

    @Override
    public List<String> setSlotsMessage() {
        return this.setSlotsMessage;
    }

    @Override
    public List<String> setSpawnUsage() {
        return this.setSpawnUsage;
    }

    @Override
    public String setSpawnSpawnSet() {
        return this.setSpawnSpawnSet;
    }

    @Override
    public String setSpawnNotInWorld() {
        return this.setSpawnNotInWorld;
    }

    @Override
    public String timerUsage() {
        return this.timerUsage;
    }

    @Override
    public String timerNotChangeable() {
        return this.timerNotChangeable;
    }

    @Override
    public String timerChanged() {
        return this.timerChanged;
    }

    @Override
    public String timerChangedSender() {
        return this.timerChangedSender;
    }

    @Override
    public String viewDistanceAlreadyRunning() {
        return this.viewDistanceAlreadyRunning;
    }

    @Override
    public String viewDistanceFinished() {
        return this.viewDistanceFinished;
    }

    @Override
    public List<String> viewDistanceStarted() {
        return this.viewDistanceStarted;
    }

    @Override
    public List<String> viewDistanceUsage() {
        return this.viewDistanceUsage;
    }
}
