package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.lunarclient.api.LunarClientEvents;
import me.qiooip.lazarus.modules.lunarclient.api.LunarEvents;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypoints;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

import java.util.Objects;

public final class LegacyLunarEvents implements LunarEvents {

    private final ListenerRegistrar listenerRegistrar;

    public LegacyLunarEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    @Override
    public void bindClient(LunarClientEvents events) {
        this.listenerRegistrar.register(new LegacyLunarClientListener(events));
    }

    @Override
    public void bindWaypoints(LunarWaypoints waypoints) {
        this.listenerRegistrar.register(new LegacyLunarWaypointListener(waypoints));
    }
}
