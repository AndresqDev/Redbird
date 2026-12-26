package me.qiooip.lazarus.modules.factions.domain;

public final class ClaimRules {

    private ClaimRules() {
    }

    public static int price(int claimSize, double pricePerBlock) {
        return (int) (claimSize * pricePerBlock);
    }

    public static boolean withinWarzone(int x1, int x2, int z1, int z2, int radius) {
        return (Math.abs(x1) <= radius && Math.abs(z1) <= radius)
            || (Math.abs(x2) <= radius && Math.abs(z2) <= radius);
    }
}
