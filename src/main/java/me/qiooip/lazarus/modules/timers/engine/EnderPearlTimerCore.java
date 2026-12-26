package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersCooldownType;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.entity.Player;

public class EnderPearlTimerCore extends PlayerTimerCore {

    private final TimersSettings settings;

    public EnderPearlTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings,
        TimersMessages messages
    ) {
        super(executor, events, players, formatting, persistence, "EnderPearlTimer",
            settings.enderPearlCooldown(), false);
        this.settings = settings;
        this.expiryMessage(messages.prefix() + messages.enderpearlExpired());
        this.format(TimersTimeFormat.MILLIS_TO_SECONDS);
        this.lunarCooldownType(TimersCooldownType.ENDERPEARL);
    }

    public String placeholder() {
        return this.settings.enderPearlPlaceholder();
    }

    public String scoreboardEntry(Player player) {
        return this.getTimeLeft(player) + "s";
    }
}
