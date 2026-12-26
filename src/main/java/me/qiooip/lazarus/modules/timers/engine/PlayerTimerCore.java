package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFile;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersSection;
import me.qiooip.lazarus.modules.timers.api.TimersTask;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class PlayerTimerCore extends TimerCore {

    protected final TimersExecutor executor;
    protected final TimersEvents events;
    protected final TimersPlayers playersPort;
    protected final TimersFormatting formatting;
    protected final TimersPersistence persistence;
    protected final Map<UUID, TimersTask> players;

    public PlayerTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers playersPort,
        TimersFormatting formatting,
        TimersPersistence persistence,
        String name,
        int delay,
        boolean persistable
    ) {
        super(name, delay, persistable);
        this.executor = executor;
        this.events = events;
        this.playersPort = playersPort;
        this.formatting = formatting;
        this.persistence = persistence;
        this.players = new HashMap<>();
    }

    @Override
    public void disable() {
        this.saveTimer();
        this.players.values().forEach(future -> future.cancel(true));
        this.players.clear();
    }

    @Override
    public void loadTimer() {
        if(!this.persistable()) return;

        TimersSection section = this.persistence.file().section(this.name());
        if(section == null) return;

        section.keys().forEach(key -> this.activate(UUID.fromString(key), (int) section.getLong(key) / 1000));
    }

    @Override
    public void saveTimer() {
        if(!this.persistable()) return;

        TimersSection section = this.persistence.file().createSection(this.name());
        this.players.forEach((uuid, future) -> section.set(uuid.toString(), future.getDelay(TimeUnit.MILLISECONDS)));
    }

    public void reactivate(Player player) {
        this.reactivate(player.getUniqueId());
    }

    public void reactivate(UUID uuid) {
        this.cancel(uuid);
        this.activate(uuid);
    }

    public void activate(Player player) {
        this.activate(player.getUniqueId());
    }

    public void activate(UUID uuid) {
        this.activate(uuid, this.delay());
    }

    public void activate(Player player, int delay) {
        this.activate(player.getUniqueId(), delay);
    }

    public void activate(UUID uuid, int delay) {
        if(delay <= 0 || this.isActive(uuid)) return;

        if(this.events.activate(uuid, this.name(), delay)) return;

        this.players.put(uuid, this.scheduleExpiry(uuid, delay));
    }

    public void activate(Player player, Runnable callable) {
        this.activate(player.getUniqueId(), callable);
    }

    public void activate(UUID uuid, Runnable callable) {
        this.activate(uuid, this.delay(), callable);
    }

    public void activate(Player player, int delay, Runnable callable) {
        this.activate(player.getUniqueId(), delay, callable);
    }

    public void activate(UUID uuid, int delay, Runnable callable) {
        if(delay <= 0 || this.isActive(uuid)) return;

        if(this.events.activate(uuid, this.name(), delay)) return;

        this.players.put(uuid, this.scheduleExpiry(uuid, delay, callable));
    }

    public void cancel(Player player) {
        this.cancel(player.getUniqueId());
    }

    public void cancel(UUID uuid) {
        if(!this.isActive(uuid)) return;

        this.events.cancel(uuid, this.name());

        this.players.remove(uuid).cancel(true);
    }

    public boolean isActive(Player player) {
        return this.isActive(player.getUniqueId());
    }

    public boolean isActive(UUID uuid) {
        return this.players.containsKey(uuid);
    }

    public long getCooldown(Player player) {
        return this.getCooldown(player.getUniqueId());
    }

    protected long getCooldown(UUID uuid) {
        TimersTask future = this.players.get(uuid);
        return future != null ? future.getDelay(TimeUnit.MILLISECONDS) : 0L;
    }

    public String getTimeLeft(Player player) {
        return this.formatting.formatTime(this.getCooldown(player), this.format());
    }

    public String getDynamicTimeLeft(Player player) {
        long remaining = this.getCooldown(player);

        if(remaining < 3_600_000L) {
            return this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_MINUTES);
        } else {
            return this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_HOURS);
        }
    }

    protected void sendMessage(UUID uuid) {
        if(this.expiryMessage() == null) return;

        Player player = this.playersPort.getPlayer(uuid);
        if(player != null) player.sendMessage(this.expiryMessage());
    }

    protected TimersTask scheduleExpiry(UUID uuid, int delay) {
        return this.executor.schedule(() -> {
            try {
                this.events.expire(uuid, this.name());

                this.players.remove(uuid);
                this.sendMessage(uuid);
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }

    protected TimersTask scheduleExpiry(UUID uuid, int delay, Runnable callable) {
        return this.executor.schedule(() -> {
            try {
                this.events.expire(uuid, this.name());

                this.players.remove(uuid);
                callable.run();
                this.sendMessage(uuid);
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }
}
