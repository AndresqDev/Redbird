package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersGames;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPurgeType;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;

public class PurgeTimerCore extends SystemTimerCore {

    private final TimersSettings settings;
    private final TimersMessages messages;
    private final TimersGames games;
    private TimersPurgeType type;

    public PurgeTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersBroadcasts broadcasts,
        TimersSettings settings,
        TimersMessages messages,
        TimersGames games
    ) {
        super(executor, events, formatting, persistence, broadcasts, "PurgeTimer", 0, true);
        this.settings = settings;
        this.messages = messages;
        this.games = games;
    }

    public void activatePurge(TimersPurgeType type, int delay, int purgeDuration) {
        this.type = type;

        if(type == TimersPurgeType.PURGE_TIMER) {
            super.activate(delay, () -> this.broadcasts.send(this.messages.purgeEnded()));
        } else {
            super.activate(delay, () -> this.games.startPurge(purgeDuration));
        }
    }

    public boolean isPurgeActive(TimersPurgeType type) {
        return this.type == type && super.isActive();
    }

    public String placeholder() {
        return this.type == TimersPurgeType.INITIAL_DELAY
            ? this.settings.purgeStartPlaceholder() : this.settings.purgePlaceholder();
    }

    public String scoreboardEntry() {
        return this.getDynamicTimeLeft();
    }
}
