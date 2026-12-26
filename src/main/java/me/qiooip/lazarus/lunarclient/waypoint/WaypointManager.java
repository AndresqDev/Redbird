package me.qiooip.lazarus.lunarclient.waypoint;

import me.qiooip.lazarus.modules.lunarclient.bukkit.LunarWaypointService;

import java.util.Objects;

public class WaypointManager {

    private final LunarWaypointService service;

    public WaypointManager(LunarWaypointService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    public void disable() {
        this.service.disable();
    }
}
