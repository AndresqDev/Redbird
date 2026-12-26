package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.timers.TimersModule;

public final class LegacyTimersWiring {

    private LegacyTimersWiring() {
    }

    public static TimersModule createModule() {
        return new TimersModule(
            new LegacyTimersSettings(),
            new LegacyTimersMessages(),
            new LegacyTimersPersistence(),
            new LegacyTimersExecutorFactory(),
            new LegacyTimersScheduler(),
            new LegacyTimersEvents(),
            new LegacyTimersPlayers(),
            new LegacyTimersFactions(),
            new LegacyTimersClaims(),
            new LegacyTimersGlass(),
            new LegacyTimersTeleport(),
            new LegacyTimersScoreboard(),
            new LegacyTimersGames(),
            new LegacyTimersLogout(),
            new LegacyTimersBroadcasts(),
            new LegacyTimersFormatting(),
            new LegacyTimersLog());
    }
}
