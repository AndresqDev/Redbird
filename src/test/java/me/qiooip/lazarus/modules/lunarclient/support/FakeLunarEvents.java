package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarClientEvents;
import me.qiooip.lazarus.modules.lunarclient.api.LunarEvents;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypoints;

import java.util.ArrayList;
import java.util.List;

public final class FakeLunarEvents implements LunarEvents {

    public final List<String> bindOrder = new ArrayList<>();
    public final List<LunarClientEvents> clientBindings = new ArrayList<>();
    public final List<LunarWaypoints> waypointBindings = new ArrayList<>();

    @Override
    public void bindClient(LunarClientEvents events) {
        this.bindOrder.add("client");
        this.clientBindings.add(events);
    }

    @Override
    public void bindWaypoints(LunarWaypoints waypoints) {
        this.bindOrder.add("waypoints");
        this.waypointBindings.add(waypoints);
    }
}
