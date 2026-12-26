package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;

public class RankReviveTimerCore extends PlayerTimerCore {

    public RankReviveTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersMessages messages
    ) {
        super(executor, events, players, formatting, persistence, "RankReviveTimer", 0, true);
        this.expiryMessage(messages.prefix() + messages.rankReviveExpired());
        this.format(TimersTimeFormat.MILLIS_TO_MINUTES);
    }
}
