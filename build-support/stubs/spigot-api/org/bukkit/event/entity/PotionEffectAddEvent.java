package org.bukkit.event.entity;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.potion.PotionEffect;

public class PotionEffectAddEvent extends PotionEffectEvent implements Cancellable {

    public enum EffectCause {
        UNKNOWN,
        PLUGIN,
        COMMAND,
        MILK,
        EXPIRATION,
        DEATH,
        OTHER
    }

    private static final HandlerList handlers = new HandlerList();
    private final EffectCause cause;
    private boolean cancelled;

    public PotionEffectAddEvent(LivingEntity entity, PotionEffect effect, EffectCause cause) {
        super(entity, effect);
        this.cause = cause;
    }

    public EffectCause getCause() {
        return this.cause;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
