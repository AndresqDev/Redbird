package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersClaims;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersGames;
import me.qiooip.lazarus.modules.timers.api.TimersGlass;
import me.qiooip.lazarus.modules.timers.api.TimersGlassType;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersSection;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PvpProtTimerCore extends PlayerTimerCore {

    private final TimersSettings settings;
    private final TimersClaims claims;
    private final TimersGlass glass;
    private final TimersGames games;
    private Map<UUID, Long> paused;

    public PvpProtTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings,
        TimersMessages messages,
        TimersClaims claims,
        TimersGlass glass,
        TimersGames games
    ) {
        super(executor, events, players, formatting, persistence, "PvpProtTimer",
            settings.pvpProtectionDuration(), true);
        this.settings = settings;
        this.claims = claims;
        this.glass = glass;
        this.games = games;
        this.paused = new HashMap<>();
        this.expiryMessage(messages.prefix() + messages.pvpProtectionExpired());
    }

    @Override
    public void loadTimer() {
        this.paused = new HashMap<>();

        TimersSection section = this.persistence.file().section("PvpProtTimer");
        if(section == null) return;

        section.keys().forEach(key -> {
            UUID uuid = UUID.fromString(key);
            this.paused.put(uuid, section.getLong(key));

            Player player = this.playersPort.getPlayer(uuid);
            if(player == null) return;

            if(!this.claims.isSafezone(player)) this.pause(player, false);
        });
    }

    @Override
    public void saveTimer() {
        super.saveTimer();

        TimersSection section = this.persistence.file().section("PvpProtTimer");
        this.paused.forEach((uuid, time) -> section.set(uuid.toString(), time));
    }

    public void clearPvpProtections() {
        this.paused.clear();

        this.players.values().forEach(future -> future.cancel(true));
        this.players.clear();
    }

    public void activate(Player player, Location location) {
        if(this.delay() <= 0 || this.games.eotwActive()) return;
        this.activate(player, this.delay(), location);
    }

    public void activate(Player player, int delay, Location location) {
        if(delay <= 0) return;

        if(this.claims.isSafezone(location)) {
            this.paused.put(player.getUniqueId(), delay * 1000L);
        } else {
            this.activate(player, delay, () -> this.glass.clearGlassVisuals(player, TimersGlassType.CLAIM_WALL));
        }
    }

    public void pause(Player player, boolean pause) {
        this.pause(player, pause, player.getLocation());
    }

    public void pause(Player player, boolean pause, Location location) {
        if(!this.isActive(player)) return;

        if(pause) {
            if(this.isPaused(player)) return;

            this.paused.put(player.getUniqueId(), this.getCooldown(player));
            super.cancel(player);
        } else {
            if(super.isActive(player)) return;

            this.activate(player, this.getSecondsLeft(player), location);

            if(super.isActive(player)) {
                this.paused.remove(player.getUniqueId());
            }
        }
    }

    private int getSecondsLeft(Player player) {
        return this.paused.get(player.getUniqueId()).intValue() / 1000;
    }

    private boolean isPaused(Player player) {
        return this.paused.containsKey(player.getUniqueId());
    }

    @Override
    public void cancel(Player player) {
        super.cancel(player);
        this.paused.remove(player.getUniqueId());

        this.glass.clearGlassVisuals(player, TimersGlassType.CLAIM_WALL);
    }

    @Override
    public boolean isActive(Player player) {
        return super.isActive(player) || this.isPaused(player);
    }

    @Override
    public long getCooldown(Player player) {
        if(this.isPaused(player)) {
            return this.paused.get(player.getUniqueId());
        } else {
            return super.getCooldown(player);
        }
    }

    @Override
    public String getTimeLeft(Player player) {
        long remaining = this.getCooldown(player);

        if(remaining < 3600000L) {
            return this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_MINUTES);
        } else {
            return this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_HOURS);
        }
    }

    public String placeholder() {
        return this.settings.pvpProtectionPlaceholder();
    }

    public String scoreboardEntry(Player player) {
        return this.getTimeLeft(player);
    }
}
