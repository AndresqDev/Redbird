package me.qiooip.lazarus.modules.pvp.api;

public enum PvpClassType {

    ARCHER("Archer"),
    BARD("Bard"),
    MINER("Miner"),
    ROGUE("Rogue"),
    MAGE("Mage"),
    BOMBER("Bomber");

    private final String name;

    PvpClassType(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
