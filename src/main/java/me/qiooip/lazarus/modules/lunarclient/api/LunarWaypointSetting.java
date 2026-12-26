package me.qiooip.lazarus.modules.lunarclient.api;

public final class LunarWaypointSetting {

    private final String key;
    private final String name;
    private final String color;
    private final boolean forced;

    public LunarWaypointSetting(String key, String name, String color, boolean forced) {
        this.key = key;
        this.name = name;
        this.color = color;
        this.forced = forced;
    }

    public String getKey() {
        return this.key;
    }

    public String getName() {
        return this.name;
    }

    public String getColor() {
        return this.color;
    }

    public boolean isForced() {
        return this.forced;
    }
}
