package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.entity.Player;

import java.util.UUID;

public class GlobalAbilitiesTimerCore extends PlayerTimerCore {

    private final TimersSettings settings;

    public GlobalAbilitiesTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings,
        TimersMessages messages
    ) {
        super(executor, events, players, formatting, persistence, "GlobalAbilitiesTimer",
            settings.abilitiesGlobalCooldownDuration(), false);
        this.settings = settings;
        this.expiryMessage(messages.prefix() + messages.abilitiesGlobalCooldownExpired());
        this.format(TimersTimeFormat.MILLIS_TO_SECONDS);
    }

    @Override
    public void activate(Player player) {
        this.activate(player.getUniqueId());
    }

    @Override
    public void activate(UUID uuid) {
        if(!this.settings.abilitiesGlobalCooldownEnabled()) return;
        super.activate(uuid);
    }

    @Override
    public String getTimeLeft(Player player) {
        return super.getTimeLeft(player) + 's';
    }

    public String placeholder() {
        return this.settings.abilitiesGlobalCooldownPlaceholder();
    }

    public String scoreboardEntry(Player player) {
        return this.getTimeLeft(player);
    }
}
