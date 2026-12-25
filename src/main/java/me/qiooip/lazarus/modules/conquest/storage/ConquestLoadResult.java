package me.qiooip.lazarus.modules.conquest.storage;

import me.qiooip.lazarus.games.conquest.ConquestData;

public final class ConquestLoadResult {

    private final ConquestData conquest;
    private final boolean contentPresent;

    public ConquestLoadResult(ConquestData conquest, boolean contentPresent) {
        this.conquest = conquest;
        this.contentPresent = contentPresent;
    }

    public ConquestData getConquest() {
        return this.conquest;
    }

    public boolean isContentPresent() {
        return this.contentPresent;
    }
}
