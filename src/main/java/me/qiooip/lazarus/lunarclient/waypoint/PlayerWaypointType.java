package me.qiooip.lazarus.lunarclient.waypoint;

import me.qiooip.lazarus.games.conquest.ZoneType;

public enum PlayerWaypointType {

    CONQUEST_RED(ZoneType.RED),
    CONQUEST_BLUE(ZoneType.BLUE),
    CONQUEST_GREEN(ZoneType.GREEN),
    CONQUEST_YELLOW(ZoneType.YELLOW),
    SPAWN,
    NETHER_SPAWN,
    END_SPAWN,
    KOTH,
    DTC,
    END_EXIT,
    FACTION_RALLY,
    FACTION_HOME,
    FOCUSED_FACTION_HOME;

    private final ZoneType conquestZone;

    PlayerWaypointType() {
        this(null);
    }

    PlayerWaypointType(ZoneType conquestZone) {
        this.conquestZone = conquestZone;
    }

    public ZoneType getConquestZone() {
        return this.conquestZone;
    }
}
