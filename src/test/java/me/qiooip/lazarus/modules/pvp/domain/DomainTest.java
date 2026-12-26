package me.qiooip.lazarus.modules.pvp.domain;

import me.qiooip.lazarus.modules.pvp.support.PvpFakes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainTest {

    @Test
    void textFormatParsesSecondsExactlyLikeLegacy() {
        assertEquals(120, TextFormat.parseSeconds("120"));
        assertEquals(120, TextFormat.parseSeconds("-120"));
        assertEquals(0, TextFormat.parseSeconds("0s"));
        assertEquals(3721, TextFormat.parseSeconds("1h2m1s"));
        assertEquals(3600, TextFormat.parseSeconds("1h"));
        assertEquals(90, TextFormat.parseSeconds("1m30s"));
        assertEquals(60, TextFormat.parseSeconds("1m"));
        assertEquals(-1, TextFormat.parseSeconds("abc"));
        assertEquals(-1, TextFormat.parseSeconds("1x"));
        assertTrue(TextFormat.isInteger("42"));
        assertTrue(TextFormat.isInteger("-42"));
        assertFalse(TextFormat.isInteger("4.2"));
        assertFalse(TextFormat.isInteger(""));
    }

    @Test
    void textFormatDurationWordsMatchesLegacyOutput() {
        assertEquals("2 minutes", TextFormat.formatDurationWords(120000L));
        assertEquals("2 minutes 5 seconds", TextFormat.formatDurationWords(125000L));
        assertEquals("0 seconds", TextFormat.formatDurationWords(0L));
    }

    @Test
    void potionDecisionAppliesStrongerOrLongerEffects() {
        assertFalse(PotionEffectDecision.shouldApply(0, 100, 1, 50));
        assertFalse(PotionEffectDecision.shouldApply(1, 49, 1, 50));
        assertTrue(PotionEffectDecision.shouldApply(1, 50, 1, 50));
        assertTrue(PotionEffectDecision.shouldApply(1, 60, 1, 50));
        assertTrue(PotionEffectDecision.shouldApply(2, 10, 1, 500));
    }

    @Test
    void potionDecisionQueuesRestoreUnderExactlyLegacyConditions() {
        assertFalse(PotionEffectDecision.shouldQueueRestore(1, 100, 1, 96));
        assertFalse(PotionEffectDecision.shouldQueueRestore(1, 100, 1, 95));
        assertFalse(PotionEffectDecision.shouldQueueRestore(1, 50, 1, 100));
        assertFalse(PotionEffectDecision.shouldQueueRestore(1, 500, 1, 11_999));
        assertTrue(PotionEffectDecision.shouldQueueRestore(1, 12_010, 1, 12_000));
        assertTrue(PotionEffectDecision.shouldQueueRestore(2, 50, 1, 100));
    }

    @Test
    void energyPoolGrowsCapsAndWithdraws() {
        PvpFakes.Clock clock = new PvpFakes.Clock();
        EnergyPool pool = new EnergyPool(clock, 120_000);
        assertEquals(0.0D, pool.powerSeconds());
        clock.advance(5_000L);
        assertEquals(5.0D, pool.powerSeconds());
        pool.withdraw(3);
        assertEquals(2.0D, pool.powerSeconds());
        clock.advance(200_000L);
        assertEquals(120.0D, pool.powerSeconds());
        pool.withdraw(1);
        assertEquals(119.0D, pool.powerSeconds());
    }
}
