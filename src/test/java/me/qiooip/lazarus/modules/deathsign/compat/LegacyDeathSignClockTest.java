package me.qiooip.lazarus.modules.deathsign.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDeathSignClock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyDeathSignClockTest {

    @Test
    void returnsSystemTime() {
        long before = System.currentTimeMillis();
        long value = new LegacyDeathSignClock().now();
        long after = System.currentTimeMillis();
        assertTrue(value >= before && value <= after);
    }
}
