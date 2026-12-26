package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;

public class KeySaleTimerCore extends SystemTimerCore {

    private final TimersSettings settings;

    public KeySaleTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersBroadcasts broadcasts,
        TimersSettings settings,
        TimersMessages messages
    ) {
        super(executor, events, formatting, persistence, broadcasts, "KeySaleTimer", 0, true);
        this.settings = settings;
        this.expiryMessage(messages.saleFinished("Key"));
    }

    public String placeholder() {
        return this.settings.keysalePlaceholder();
    }

    public String scoreboardEntry() {
        return this.getDynamicTimeLeft();
    }
}
