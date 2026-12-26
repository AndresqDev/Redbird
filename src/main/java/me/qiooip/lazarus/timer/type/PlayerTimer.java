package me.qiooip.lazarus.timer.type;

import me.qiooip.lazarus.modules.timers.engine.PlayerTimerCore;
import me.qiooip.lazarus.timer.Timer;
import me.qiooip.lazarus.utils.Tasks.Callable;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PlayerTimer extends Timer {

    protected final PlayerTimerCore playerCore;

    public PlayerTimer(PlayerTimerCore core) {
        super(core);
        this.playerCore = core;
    }

    @Override
    public void disable() {
        this.playerCore.disable();
    }

    protected void loadTimer() {
        this.playerCore.loadTimer();
    }

    public void saveTimer() {
        this.playerCore.saveTimer();
    }

    public void reactivate(Player player) {
        this.playerCore.reactivate(player);
    }

    public void reactivate(UUID uuid) {
        this.playerCore.reactivate(uuid);
    }

    public void activate(Player player) {
        this.playerCore.activate(player);
    }

    public void activate(UUID uuid) {
        this.playerCore.activate(uuid);
    }

    public void activate(Player player, int delay) {
        this.playerCore.activate(player, delay);
    }

    public void activate(UUID uuid, int delay) {
        this.playerCore.activate(uuid, delay);
    }

    public void activate(Player player, Callable callable) {
        this.playerCore.activate(player, wrap(callable));
    }

    public void activate(UUID uuid, Callable callable) {
        this.playerCore.activate(uuid, wrap(callable));
    }

    public void activate(Player player, int delay, Callable callable) {
        this.playerCore.activate(player, delay, wrap(callable));
    }

    public void activate(UUID uuid, int delay, Callable callable) {
        this.playerCore.activate(uuid, delay, wrap(callable));
    }

    public void cancel(Player player) {
        this.playerCore.cancel(player);
    }

    public void cancel(UUID uuid) {
        this.playerCore.cancel(uuid);
    }

    public boolean isActive(Player player) {
        return this.playerCore.isActive(player);
    }

    public boolean isActive(UUID uuid) {
        return this.playerCore.isActive(uuid);
    }

    protected long getCooldown(Player player) {
        return this.playerCore.getCooldown(player);
    }

    public String getTimeLeft(Player player) {
        return this.playerCore.getTimeLeft(player);
    }

    public String getDynamicTimeLeft(Player player) {
        return this.playerCore.getDynamicTimeLeft(player);
    }

    private static Runnable wrap(Callable callable) {
        return () -> callable.call();
    }
}
