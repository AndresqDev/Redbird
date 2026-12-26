package me.qiooip.lazarus.modules.factions.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FactionDtrRulesTest {

    @Test
    void positiveOrZeroMinDtrUsesFallbackRaidableValue() {
        assertEquals(-6.5D, FactionDtrRules.raidableDtr(0D));
        assertEquals(-6.5D, FactionDtrRules.raidableDtr(0.25D));
        assertEquals(-6.5D, FactionDtrRules.raidableDtr(10D));
    }

    @Test
    void negativeMinDtrIsPreserved() {
        assertEquals(-4.25D, FactionDtrRules.raidableDtr(-4.25D));
        assertEquals(-6.5D, FactionDtrRules.raidableDtr(-6.5D));
        assertEquals(-1D, FactionDtrRules.raidableDtr(-1D));
    }
}
