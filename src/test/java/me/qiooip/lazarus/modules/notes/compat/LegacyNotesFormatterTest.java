package me.qiooip.lazarus.modules.notes.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyNotesFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyNotesFormatterTest {

    @Test
    void joinArrayAndIntegerCheckDelegateToLegacyStringUtils() {
        LegacyNotesFormatter formatter = new LegacyNotesFormatter();

        assertEquals("first second third",
            formatter.joinArray(new String[]{"add", "Target", "first", "second", "third"}, " ", 3));
        assertEquals("", formatter.joinArray(new String[]{"add", "Target"}, " ", 3));
        assertEquals("a§cb", formatter.joinArray(new String[]{"a", "b"}, "&c", 1));
        assertEquals("Target", formatter.joinArray(new String[]{"add", "Target"}, " ", 2));

        assertTrue(formatter.isInteger("12"));
        assertTrue(formatter.isInteger("-7"));
        assertTrue(formatter.isInteger("2147483647"));
        assertFalse(formatter.isInteger("1.5"));
        assertFalse(formatter.isInteger("2147483648"));
        assertFalse(formatter.isInteger(""));
    }
}
