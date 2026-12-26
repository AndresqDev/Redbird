package me.qiooip.lazarus.modules.factions.commands.api;

import org.bukkit.Location;

public final class FactionsSelection {

    private final FactionsSelectionType type;
    private final boolean bothPositionsSet;
    private final Location posOne;
    private final Location posTwo;

    public FactionsSelection(FactionsSelectionType type, boolean bothPositionsSet, Location posOne, Location posTwo) {
        this.type = type;
        this.bothPositionsSet = bothPositionsSet;
        this.posOne = posOne;
        this.posTwo = posTwo;
    }

    public FactionsSelectionType getType() {
        return this.type;
    }

    public boolean areBothPositionsSet() {
        return this.bothPositionsSet;
    }

    public Location getPosOne() {
        return this.posOne;
    }

    public Location getPosTwo() {
        return this.posTwo;
    }
}
