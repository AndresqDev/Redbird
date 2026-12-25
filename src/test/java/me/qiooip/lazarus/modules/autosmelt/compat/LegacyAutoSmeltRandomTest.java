package me.qiooip.lazarus.modules.autosmelt.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltRandom;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyAutoSmeltRandomTest {

    @Test
    void returnsValuesWithinLeastInclusiveBoundExclusive() {
        LegacyAutoSmeltRandom random = new LegacyAutoSmeltRandom();
        for(int index = 0; index < 200; index++) {
            int value = random.nextInt(3, 6);
            assertTrue(value >= 3 && value < 6);
        }
    }
}
