package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersCooldownType;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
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

public class HomeTimerCore extends PlayerTimerCore {

    private final TimersSettings settings;
    private final TimersScheduler scheduler;
    private final TimersTeleport teleport;

    public HomeTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings,
        TimersMessages messages,
        TimersScheduler scheduler,
        TimersTeleport teleport
    ) {
        super(executor, events, players, formatting, persistence, "HomeTimer", 0, false);
        this.settings = settings;
        this.scheduler = scheduler;
        this.teleport = teleport;
        this.expiryMessage(messages.factionPrefix() + messages.factionsHomeTeleported());
        this.format(TimersTimeFormat.MILLIS_TO_SECONDS);
        this.lunarCooldownType(TimersCooldownType.HOME);
    }

    public void activate(Player player, int delay, Location location) {
        super.activate(player, delay, () -> this.scheduler.sync(
            () -> this.teleport.teleportWithChunkLoad(player, location)));
    }

    public String placeholder() {
        return this.settings.homePlaceholder();
    }

    public String scoreboardEntry(Player player) {
        return this.getTimeLeft(player) + "s";
    }
}
