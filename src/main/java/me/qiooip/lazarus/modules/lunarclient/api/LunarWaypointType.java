package me.qiooip.lazarus.modules.lunarclient.api;

public enum LunarWaypointType {

    CONQUEST_RED(LunarConquestZone.RED),
    CONQUEST_BLUE(LunarConquestZone.BLUE),
    CONQUEST_GREEN(LunarConquestZone.GREEN),
    CONQUEST_YELLOW(LunarConquestZone.YELLOW),
    SPAWN,
    NETHER_SPAWN,
    END_SPAWN,
    KOTH,
    DTC,
    END_EXIT,
    FACTION_RALLY,
    FACTION_HOME,
    FOCUSED_FACTION_HOME;

    private final LunarConquestZone conquestZone;

    LunarWaypointType() {
        this(null);
    }

    LunarWaypointType(LunarConquestZone conquestZone) {
        this.conquestZone = conquestZone;
    }

    public LunarConquestZone getConquestZone() {
        return this.conquestZone;
    }
}
