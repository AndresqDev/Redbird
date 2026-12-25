package me.qiooip.lazarus.modules.koth.storage;

import me.qiooip.lazarus.games.koth.KothData;

import java.util.List;

public final class KothLoadResult {

    private final List<KothData> koths;
    private final boolean contentPresent;

    public KothLoadResult(List<KothData> koths, boolean contentPresent) {
        this.koths = koths;
        this.contentPresent = contentPresent;
    }

    public List<KothData> getKoths() {
        return this.koths;
    }

    public boolean isContentPresent() {
        return this.contentPresent;
    }
}
