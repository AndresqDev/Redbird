package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.lunarclient.cooldown.CooldownType;
import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownType;
import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldowns;
import me.qiooip.lazarus.modules.lunarclient.api.LunarTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.timer.Timer;
import me.qiooip.lazarus.timer.event.TimerActivateEvent;
import me.qiooip.lazarus.timer.event.TimerCancelEvent;
import me.qiooip.lazarus.timer.event.TimerExpireEvent;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Objects;

public final class LegacyLunarTimers implements LunarTimers, Listener {

    private final ListenerRegistrar listenerRegistrar;
    private LunarCooldowns cooldowns;

    public LegacyLunarTimers(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    @Override
    public void bind(LunarCooldowns cooldowns) {
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
        this.listenerRegistrar.register(this);
    }

    @EventHandler(ignoreCancelled = true)
    public void onTimerActivate(TimerActivateEvent event) {
        LunarCooldownType type = cooldownType(event.getTimer());
        if(type == null) return;

        this.cooldowns.onTimerActivate(event.getUuid(), event.getDelay(), type);
    }

    @EventHandler
    public void onTimerCancel(TimerCancelEvent event) {
        LunarCooldownType type = cooldownType(event.getTimer());
        if(type == null) return;

        this.cooldowns.onTimerCancel(event.getUuid(), type);
    }

    @EventHandler
    public void onTimerExpire(TimerExpireEvent event) {
        LunarCooldownType type = cooldownType(event.getTimer());
        if(type == null) return;

        this.cooldowns.onTimerExpire(event.getUuid(), type);
    }

    private static LunarCooldownType cooldownType(Timer timer) {
        if(!(timer instanceof PlayerTimer)) return null;

        CooldownType type = timer.getLunarCooldownType();
        return type == null ? null : LunarCooldownType.valueOf(type.name());
    }
}
