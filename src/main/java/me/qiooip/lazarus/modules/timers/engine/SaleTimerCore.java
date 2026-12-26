package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;

public class SaleTimerCore extends SystemTimerCore {

    private final TimersSettings settings;

    public SaleTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersBroadcasts broadcasts,
        TimersSettings settings,
        TimersMessages messages
    ) {
        super(executor, events, formatting, persistence, broadcasts, "SaleTimer", 0, true);
        this.settings = settings;
        this.expiryMessage(messages.saleFinished("Store"));
    }

    public String placeholder() {
        return this.settings.salePlaceholder();
    }

    public String scoreboardEntry() {
        return this.getDynamicTimeLeft();
    }
}
