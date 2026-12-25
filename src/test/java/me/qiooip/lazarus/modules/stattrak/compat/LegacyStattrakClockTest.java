package me.qiooip.lazarus.modules.stattrak.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStattrakClock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyStattrakClockTest {

    @Test
    void returnsSystemTime() {
        long before = System.currentTimeMillis();
        long value = new LegacyStattrakClock().now();
        long after = System.currentTimeMillis();
        assertTrue(value >= before && value <= after);
    }
}
