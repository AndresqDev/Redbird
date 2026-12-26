package me.qiooip.lazarus.modules.lunarclient.api;

public final class LunarCooldownSetting {

    private final String key;
    private final String name;
    private final String materialId;

    public LunarCooldownSetting(String key, String name, String materialId) {
        this.key = key;
        this.name = name;
        this.materialId = materialId;
    }

    public String getKey() {
        return this.key;
    }

    public String getName() {
        return this.name;
    }

    public String getMaterialId() {
        return this.materialId;
    }
}
