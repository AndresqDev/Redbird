package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersCooldownType;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersGlass;
import me.qiooip.lazarus.modules.timers.api.TimersGlassType;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.entity.Player;

import java.util.UUID;

public class CombatTagTimerCore extends PlayerTimerCore {

    private final TimersSettings settings;
    private final TimersGlass glass;

    public CombatTagTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings,
        TimersMessages messages,
        TimersGlass glass
    ) {
        super(executor, events, players, formatting, persistence, "CombatTagTimer",
            settings.combatTagDuration(), false);
        this.settings = settings;
        this.glass = glass;
        this.expiryMessage(messages.prefix() + messages.combatTagExpired());
        this.format(TimersTimeFormat.MILLIS_TO_MINUTES);
        this.lunarCooldownType(TimersCooldownType.COMBAT_TAG);
    }

    @Override
    public void activate(Player player) {
        this.activate(player, this.delay());
    }

    @Override
    public void activate(Player player, int delay) {
        this.activate(player.getUniqueId(), delay);
    }

    @Override
    public void activate(UUID uuid, int delay) {
        super.cancel(uuid);

        super.activate(uuid, delay, () -> {
            Player player = this.playersPort.getPlayer(uuid);
            if(player == null) return;

            this.glass.clearGlassVisuals(player, TimersGlassType.SPAWN_WALL);
        });
    }

    @Override
    public void cancel(Player player) {
        super.cancel(player);
        this.glass.clearGlassVisuals(player, TimersGlassType.SPAWN_WALL);
    }

    public String placeholder() {
        return this.settings.combatTagPlaceholder();
    }

    public String scoreboardEntry(Player player) {
        return this.getTimeLeft(player);
    }
}
