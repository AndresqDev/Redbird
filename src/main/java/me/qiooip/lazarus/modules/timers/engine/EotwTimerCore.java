package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersGames;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;

public class EotwTimerCore extends SystemTimerCore {

    private final TimersSettings settings;
    private final TimersGames games;

    public EotwTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersBroadcasts broadcasts,
        TimersSettings settings,
        TimersGames games
    ) {
        super(executor, events, formatting, persistence, broadcasts, "EotwTimer", 0, true);
        this.settings = settings;
        this.games = games;
        this.format(TimersTimeFormat.MILLIS_TO_MINUTES);
    }

    public void activateEotw(int delay) {
        super.activate(delay, () -> this.games.startEotw(delay));
    }

    public String placeholder() {
        return this.settings.eotwStartPlaceholder();
    }

    public String scoreboardEntry() {
        return this.getTimeLeft();
    }
}
