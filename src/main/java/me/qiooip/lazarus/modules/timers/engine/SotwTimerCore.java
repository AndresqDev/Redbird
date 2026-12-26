package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersGames;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersScoreboard;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import org.bukkit.entity.Player;

public class SotwTimerCore extends SystemTimerCore {

    private final TimersSettings settings;
    private final TimersMessages messages;
    private final TimersScoreboard scoreboard;
    private final TimersGames games;

    public SotwTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersBroadcasts broadcasts,
        TimersSettings settings,
        TimersMessages messages,
        TimersScoreboard scoreboard,
        TimersGames games
    ) {
        super(executor, events, formatting, persistence, broadcasts, "SotwTimer",
            settings.sotwDefaultTimeMinutes() * 60, true);
        this.settings = settings;
        this.messages = messages;
        this.scoreboard = scoreboard;
        this.games = games;
    }

    @Override
    public void activate(int delay) {
        super.activate(delay, () -> {
            this.games.showSotwInvisiblePlayers();
            this.scoreboard.updateTabRelationsOnline(false);
            this.broadcasts.send(this.messages.sotwEnded());
        });
    }

    public String placeholder(Player player) {
        if(this.games.isPlayerSotwEnabled(player)) {
            return this.settings.sotwEnablePlaceholder();
        } else {
            return this.settings.sotwPlaceholder();
        }
    }

    public String scoreboardEntry(Player player) {
        return this.getDynamicTimeLeft();
    }
}
