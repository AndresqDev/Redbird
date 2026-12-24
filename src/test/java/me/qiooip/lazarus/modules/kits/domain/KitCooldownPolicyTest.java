package me.qiooip.lazarus.modules.kits.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitCooldownPolicyTest {

    private final KitCooldownPolicy policy = new KitCooldownPolicy();

    @ParameterizedTest(name = "delay={0} bypass={1} available={2} now={3} -> {4}")
    @CsvSource(nullValues = "none", value = {
        "0, false, none, 1000, false",
        "0, false, -1, 1000, false",
        "0, false, 1001, 1000, false",
        "30, true, none, 1000, false",
        "30, true, -1, 1000, false",
        "30, true, 1001, 1000, false",
        "30, false, none, 1000, false",
        "30, false, -1, 1000, true",
        "30, false, 1000, 1000, false",
        "30, false, 999, 1000, false",
        "30, false, 1001, 1000, true",
        "30, false, 2000, 1000, true",
        "-1, false, 1000, 1000, false",
        "-5, false, 1001, 1000, true",
        "-5, false, 1000, 1000, false",
        "-5, false, -1, 1000, true"
    })
    void resolvesCooldownAtBoundaries(int delaySeconds, boolean bypass, Long availableAt, long now, boolean expected) {
        assertTrue(this.policy.isOnCooldown(delaySeconds, bypass, availableAt, now) == expected);
    }

    @Test
    void cooldownBoundaryIsStrictAroundAvailabilityTime() {
        for (long now : new long[] {1_000L, 1_001L, 1_700_000_000_000L, Long.MAX_VALUE - 10}) {
            for (long offset = -3; offset <= 3; offset++) {
                long availableAt = now + offset - 2;
                boolean expected = now < availableAt;
                assertEquals(expected, this.policy.isOnCooldown(10, false, availableAt, now));
            }
        }
    }

    @Test
    void oneTimeKitIsBlockedForeverAfterUse() {
        for (long now : new long[] {0L, 1L, 1_700_000_000_000L, Long.MAX_VALUE}) {
            assertTrue(this.policy.isOnCooldown(30, false, -1L, now));
        }
    }

    @Test
    void bypassWinsOverEveryStoredCooldown() {
        for (int delay : new int[] {-1, 0, 1, 30, 86_400}) {
            assertFalse(this.policy.isOnCooldown(delay, true, 10_000L, 1_000L));
            assertFalse(this.policy.isOnCooldown(delay, true, -1L, 1_000L));
        }
    }

    @Test
    void zeroDelayWinsOverEveryStoredCooldown() {
        assertFalse(this.policy.isOnCooldown(0, false, -1L, 1_000L));
        assertFalse(this.policy.isOnCooldown(0, false, 9_999L, 1_000L));
        assertFalse(this.policy.isOnCooldown(0, false, null, 1_000L));
    }

    @Test
    void calculatesNextAvailabilityInMilliseconds() {
        assertEquals(1_000L, this.policy.nextAvailableAt(0, 1_000L));
        assertEquals(31_000L, this.policy.nextAvailableAt(30, 1_000L));
        assertEquals(86_401_000L, this.policy.nextAvailableAt(86_400, 1_000L));
        assertEquals(-1L, this.policy.nextAvailableAt(-1, 1_000L));
        assertEquals(-1L, this.policy.nextAvailableAt(-1, 0L));
    }

    @Test
    void negativeDelaysOtherThanOneTimeUseTheRawFormula() {
        assertEquals(1_000L - 5_000L, this.policy.nextAvailableAt(-5, 1_000L));
        assertEquals(1_000L - 10_000L, this.policy.nextAvailableAt(-10, 1_000L));
    }

    @Test
    void appliedCooldownBecomesAvailableAtItsExactTimestamp() {
        long now = 50_000L;
        long availableAt = this.policy.nextAvailableAt(60, now);

        assertTrue(this.policy.isOnCooldown(60, false, availableAt, now));
        assertTrue(this.policy.isOnCooldown(60, false, availableAt, availableAt - 1));
        assertFalse(this.policy.isOnCooldown(60, false, availableAt, availableAt));
        assertFalse(this.policy.isOnCooldown(60, false, availableAt, availableAt + 1));
    }
}
