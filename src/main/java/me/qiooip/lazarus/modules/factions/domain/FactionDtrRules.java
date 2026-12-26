package me.qiooip.lazarus.modules.factions.domain;

public final class FactionDtrRules {

    public static final double RAIDABLE_FALLBACK_DTR = -6.5D;

    private FactionDtrRules() {
    }

    public static double raidableDtr(double configuredMinDtr) {
        return configuredMinDtr >= 0D ? RAIDABLE_FALLBACK_DTR : configuredMinDtr;
    }
}
