package me.qiooip.lazarus.modules.bottle.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyBottleFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyBottleFormatterTest {

    @Test
    void isIntegerDelegatesToLegacyUtils() {
        LegacyBottleFormatter formatter = new LegacyBottleFormatter();
        assertTrue(formatter.isInteger("123"));
        assertTrue(formatter.isInteger("-5"));
        assertFalse(formatter.isInteger("1.2"));
        assertFalse(formatter.isInteger("abc"));
        assertFalse(formatter.isInteger(""));
    }
}
