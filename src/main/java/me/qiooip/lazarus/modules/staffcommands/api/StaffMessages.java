package me.qiooip.lazarus.modules.staffcommands.api;

import java.util.List;

public interface StaffMessages {

    String prefix();

    String commandsForPlayersOnly();

    String commandsForConsoleOnly();

    String commandsNoPermission();

    String commandsPlayerNotOnline();

    String commandsInvalidNumber();

    String commandsInvalidDuration();

    String copyInventoryUsage();

    String copyInventoryCopied();

    List<String> customTimerUsage();

    String customTimerNotRunning();

    String exitDoesntExist();

    String exitTeleported();

    List<String> hardResetUsage();

    String lagWorldFormat();

    List<String> lagMessage();

    String lastDeathsUsage();

    String lastDeathsHeaderFormat();

    String lastDeathsDeathMessageFormat();

    String lastDeathsNoDeathsYet();

    String lastKillsUsage();

    String lastKillsHeaderFormat();

    String lastKillsKillMessageFormat();

    String lastKillsNoKillsYet();

    String playtimeUsage();

    String playtimeMessage();

    List<String> saleUsage();

    String saleStarted();

    String saleStopped();

    String saleExceptionAlreadyRunning();

    String saleExceptionNotRunning();

    List<String> setExitUsage();

    String setExitExitSet();

    String setReclaimUsage();

    String setReclaimInvalidBoolean();

    String setReclaimSetUsedMessage();

    String setReclaimSetNotUsedMessage();

    String setSlotsUsage();

    List<String> setSlotsMessage();

    List<String> setSpawnUsage();

    String setSpawnSpawnSet();

    String setSpawnNotInWorld();

    String timerUsage();

    String timerNotChangeable();

    String timerChanged();

    String timerChangedSender();

    String viewDistanceAlreadyRunning();

    String viewDistanceFinished();

    List<String> viewDistanceStarted();

    List<String> viewDistanceUsage();
}
