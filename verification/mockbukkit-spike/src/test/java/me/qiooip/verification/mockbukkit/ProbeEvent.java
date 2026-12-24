package me.qiooip.verification.mockbukkit;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ProbeEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final String payload;

    public ProbeEvent(String payload) {
        this.payload = payload;
    }

    public String getPayload() {
        return this.payload;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
