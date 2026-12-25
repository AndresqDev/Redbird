package me.qiooip.lazarus.modules.stats.api;

public final class StatsItemTemplate {

    private final String name;
    private final String replace;
    private final String materialId;
    private final int slot;

    public StatsItemTemplate(String name, String replace, String materialId, int slot) {
        this.name = name;
        this.replace = replace;
        this.materialId = materialId;
        this.slot = slot;
    }

    public String getName() {
        return this.name;
    }

    public String getReplace() {
        return this.replace;
    }

    public String getMaterialId() {
        return this.materialId;
    }

    public int getSlot() {
        return this.slot;
    }
}
