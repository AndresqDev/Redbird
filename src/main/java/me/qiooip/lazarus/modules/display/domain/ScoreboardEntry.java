package me.qiooip.lazarus.modules.display.domain;

public final class ScoreboardEntry {

    private final String prefix;
    private final String name;
    private final String suffix;

    public ScoreboardEntry(String prefix, String name, String suffix) {
        this.prefix = prefix;
        this.name = name;
        this.suffix = suffix;
    }

    public String getPrefix() {
        return this.prefix;
    }

    public String getName() {
        return this.name;
    }

    public String getSuffix() {
        return this.suffix;
    }
}
