package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersCooldownType;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersLogout;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersScheduler;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.entity.Player;

public class LogoutTimerCore extends PlayerTimerCore {

    private final TimersSettings settings;
    private final TimersScheduler scheduler;
    private final TimersLogout logout;

    public LogoutTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings,
        TimersScheduler scheduler,
        TimersLogout logout
    ) {
        super(executor, events, players, formatting, persistence, "LogoutTimer",
            settings.logoutDelay(), false);
        this.settings = settings;
        this.scheduler = scheduler;
        this.logout = logout;
        this.format(TimersTimeFormat.MILLIS_TO_SECONDS);
        this.lunarCooldownType(TimersCooldownType.LOGOUT);
    }

    @Override
    public void activate(Player player) {
        super.activate(player, () -> this.scheduler.sync(() -> this.logout.logout(player)));
    }

    public String placeholder() {
        return this.settings.logoutPlaceholder();
    }

    public String scoreboardEntry(Player player) {
        return this.getTimeLeft(player) + "s";
    }
}
