package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsClock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyTopCommandsClockTest {

    @Test
    void returnsSystemTimeMillis() {
        long before = System.currentTimeMillis();
        long value = new LegacyTopCommandsClock().currentTimeMillis();
        long after = System.currentTimeMillis();
        assertTrue(value >= before && value <= after);
    }
}
