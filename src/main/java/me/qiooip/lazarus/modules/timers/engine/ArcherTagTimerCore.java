package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersScoreboard;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ArcherTagTimerCore extends PlayerTimerCore {

    private final TimersSettings settings;
    private final TimersScoreboard scoreboard;

    public ArcherTagTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings,
        TimersMessages messages,
        TimersScoreboard scoreboard
    ) {
        super(executor, events, players, formatting, persistence, "ArcherTagTimer",
            settings.archerTagDuration(), false);
        this.settings = settings;
        this.scoreboard = scoreboard;
        this.expiryMessage(messages.prefix() + messages.archerTagExpired());
        this.format(TimersTimeFormat.MILLIS_TO_SECONDS);
    }

    @Override
    public void activate(Player player) {
        this.activate(player.getUniqueId());
    }

    @Override
    public void activate(UUID uuid) {
        super.cancel(uuid);

        super.activate(uuid, () -> {
            Player player = this.playersPort.getPlayer(uuid);

            if(player != null) {
                this.scoreboard.updateTabRelations(player, false);
            }
        });
    }

    public String placeholder() {
        return this.settings.archerTagPlaceholder();
    }

    public String scoreboardEntry(Player player) {
        return this.getTimeLeft(player) + "s";
    }
}
