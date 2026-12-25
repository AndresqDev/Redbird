package me.qiooip.lazarus.modules.salvage.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySalvageRandom;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacySalvageRandomTest {

    @Test
    void returnsValuesBelowBound() {
        LegacySalvageRandom random = new LegacySalvageRandom();
        for(int index = 0; index < 100; index++) {
            int value = random.nextInt(3);
            assertTrue(value >= 0 && value < 3);
        }
    }
}
