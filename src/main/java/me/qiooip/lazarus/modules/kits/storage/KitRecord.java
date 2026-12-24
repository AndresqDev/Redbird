package me.qiooip.lazarus.modules.kits.storage;

public final class KitRecord {

    private final String name;
    private final String type;
    private final int delay;
    private final String contents;
    private final String armor;

    public KitRecord(String name, String type, int delay, String contents, String armor) {
        this.name = name;
        this.type = type;
        this.delay = delay;
        this.contents = contents;
        this.armor = armor;
    }

    public String getName() {
        return this.name;
    }

    public String getType() {
        return this.type;
    }

    public int getDelay() {
        return this.delay;
    }

    public String getContents() {
        return this.contents;
    }

    public String getArmor() {
        return this.armor;
    }
}
