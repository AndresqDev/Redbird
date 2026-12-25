package me.qiooip.lazarus.modules.cobwebremover.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyCobwebRemoverClock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyCobwebRemoverClockTest {

    @Test
    void returnsSystemTimeMillis() {
        long before = System.currentTimeMillis();
        long now = new LegacyCobwebRemoverClock().currentTimeMillis();
        long after = System.currentTimeMillis();
        assertTrue(now >= before && now <= after);
    }
}
