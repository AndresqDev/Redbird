package org.bukkit.event.entity;

import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

public class EnderpearlLandEvent extends EntityEvent implements Cancellable {

    public enum Reason {
        BLOCK
    }

    private final Reason reason;
    private boolean cancelled;

    public EnderpearlLandEvent(Entity entity, Reason reason) {
        super(entity);
        this.reason = reason;
    }

    @Override
    public EnderPearl getEntity() {
        return (EnderPearl) this.entity;
    }

    public Reason getReason() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isCancelled() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCancelled(boolean cancel) {
        throw new UnsupportedOperationException();
    }

    @Override
    public HandlerList getHandlers() {
        throw new UnsupportedOperationException();
    }
}
