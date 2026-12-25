package me.qiooip.lazarus.modules.eotw.support;

import me.qiooip.lazarus.modules.eotw.api.EotwSettings;

public final class FakeEotwSettings implements EotwSettings {

    public boolean clearDeathbansOnStart = true;
    public double factionMinDtr = -6.5D;

    @Override
    public boolean clearDeathbansOnStart() {
        return this.clearDeathbansOnStart;
    }

    @Override
    public double factionMinDtr() {
        return this.factionMinDtr;
    }
}
