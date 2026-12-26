package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersCooldownType;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFactions;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersScheduler;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTeleport;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class StuckTimerCore extends PlayerTimerCore {

    private final TimersSettings settings;
    private final TimersScheduler scheduler;
    private final TimersTeleport teleport;
    private final TimersFactions factions;

    public StuckTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings,
        TimersMessages messages,
        TimersScheduler scheduler,
        TimersTeleport teleport,
        TimersFactions factions
    ) {
        super(executor, events, players, formatting, persistence, "StuckTimer",
            settings.factionStuckWarmup(), false);
        this.settings = settings;
        this.scheduler = scheduler;
        this.teleport = teleport;
        this.factions = factions;
        this.expiryMessage(messages.factionPrefix() + messages.factionsStuckTeleported());
        this.format(TimersTimeFormat.MILLIS_TO_MINUTES);
        this.lunarCooldownType(TimersCooldownType.STUCK);
    }

    public void activate(Player player, Location location) {
        super.activate(player, () -> this.scheduler.sync(
            () -> this.teleport.teleportWithChunkLoad(player, location)));
    }

    @Override
    public void cancel(Player player) {
        super.cancel(player);
        this.factions.removeStuckInitialLocation(player);
    }

    public String placeholder() {
        return this.settings.stuckPlaceholder();
    }

    public String scoreboardEntry(Player player) {
        return this.getTimeLeft(player);
    }
}
