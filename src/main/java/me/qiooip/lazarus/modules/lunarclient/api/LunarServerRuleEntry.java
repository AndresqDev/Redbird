package me.qiooip.lazarus.modules.lunarclient.api;

public final class LunarServerRuleEntry {

    private final String key;
    private final boolean string;
    private final String stringValue;
    private final boolean booleanValue;

    public LunarServerRuleEntry(String key, String stringValue) {
        this.key = key;
        this.string = true;
        this.stringValue = stringValue;
        this.booleanValue = false;
    }

    public LunarServerRuleEntry(String key, boolean booleanValue) {
        this.key = key;
        this.string = false;
        this.stringValue = null;
        this.booleanValue = booleanValue;
    }

    public String getKey() {
        return this.key;
    }

    public boolean isString() {
        return this.string;
    }

    public String getStringValue() {
        return this.stringValue;
    }

    public boolean getBooleanValue() {
        return this.booleanValue;
    }
}
