package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import org.bukkit.entity.Player;

public class GAppleTimerCore extends PlayerTimerCore {

    private final TimersSettings settings;

    public GAppleTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings,
        TimersMessages messages
    ) {
        super(executor, events, players, formatting, persistence, "GAppleTimer",
            settings.enchantedGoldenAppleCooldown(), true);
        this.settings = settings;
        this.expiryMessage(messages.prefix() + messages.enchantedAppleExpired());
    }

    public String placeholder() {
        return this.settings.enchantedGoldenApplePlaceholder();
    }

    public String scoreboardEntry(Player player) {
        return this.getDynamicTimeLeft(player);
    }
}
