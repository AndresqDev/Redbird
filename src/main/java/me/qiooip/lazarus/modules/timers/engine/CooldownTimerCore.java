package me.qiooip.lazarus.modules.timers.engine;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersTask;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class CooldownTimerCore extends PlayerTimerCore {

    private final Table<UUID, String, TimersTask> cooldowns;

    public CooldownTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence
    ) {
        super(executor, events, players, formatting, persistence, "CooldownTimer", 0, false);
        this.cooldowns = HashBasedTable.create();
        this.format(TimersTimeFormat.MILLIS_TO_SECONDS);
    }

    @Override
    public void disable() {
        this.cooldowns.values().forEach(future -> future.cancel(true));
        this.cooldowns.clear();
    }

    public void activate(Player player, String cooldown, int delay, String message) {
        this.activate(player.getUniqueId(), cooldown, delay, message);
    }

    private void activate(UUID uuid, String cooldown, int delay, String message) {
        if(delay <= 0 || this.isActive(uuid, cooldown)) return;
        this.cooldowns.put(uuid, cooldown, this.scheduleExpiry(uuid, cooldown, delay, message));
    }

    public void activate(Player player, String cooldown, int delay, String message, Runnable callable) {
        this.activate(player.getUniqueId(), cooldown, delay, message, callable);
    }

    private void activate(UUID uuid, String cooldown, int delay, String message, Runnable callable) {
        if(delay <= 0 || this.isActive(uuid, cooldown)) return;
        this.cooldowns.put(uuid, cooldown, this.scheduleExpiry(uuid, cooldown, delay, message, callable));
    }

    public void cancel(Player player, String cooldown) {
        this.cancel(player.getUniqueId(), cooldown);
    }

    private void cancel(UUID uuid, String cooldown) {
        if(!this.isActive(uuid, cooldown)) return;

        this.cooldowns.remove(uuid, cooldown).cancel(true);
    }

    public boolean isActive(Player player, String cooldown) {
        return this.isActive(player.getUniqueId(), cooldown);
    }

    private boolean isActive(UUID uuid, String cooldown) {
        return this.cooldowns.contains(uuid, cooldown);
    }

    public long getCooldown(Player player, String cooldown) {
        return this.getCooldown(player.getUniqueId(), cooldown);
    }

    private long getCooldown(UUID uuid, String cooldown) {
        return this.cooldowns.get(uuid, cooldown).getDelay(TimeUnit.MILLISECONDS);
    }

    public String getTimeLeft(Player player, String cooldown) {
        return this.formatting.formatTime(this.getCooldown(player, cooldown), this.format());
    }

    public String getDynamicTimeLeft(Player player, String cooldown) {
        long remaining = this.getCooldown(player, cooldown);

        if(remaining < 3_600_000L) {
            return this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_MINUTES);
        } else {
            return this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_HOURS);
        }
    }

    private TimersTask scheduleExpiry(UUID uuid, String cooldown, int delay, String message) {
        return this.executor.schedule(() -> {
            try {
                this.cooldowns.remove(uuid, cooldown);

                if(message == null) return;

                Player player = this.playersPort.getPlayer(uuid);
                if(player != null) player.sendMessage(message);
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }

    private TimersTask scheduleExpiry(UUID uuid, String cooldown, int delay, String message, Runnable callable) {
        return this.executor.schedule(() -> {
            try {
                this.cooldowns.remove(uuid, cooldown);
                callable.run();

                if(message == null) return;

                Player player = this.playersPort.getPlayer(uuid);
                if(player != null) player.sendMessage(message);
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }
}
