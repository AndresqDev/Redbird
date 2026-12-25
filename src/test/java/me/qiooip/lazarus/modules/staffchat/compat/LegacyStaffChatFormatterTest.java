package me.qiooip.lazarus.modules.staffchat.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStaffChatFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyStaffChatFormatterTest {

    @Test
    void joinsFromLegacyStartIndexAndTranslatesDelimiter() {
        LegacyStaffChatFormatter formatter = new LegacyStaffChatFormatter();

        assertEquals("one two three", formatter.joinArguments(
            new String[]{"one", "two", "three"}, " ", 1));
        assertEquals("two three", formatter.joinArguments(
            new String[]{"one", "two", "three"}, " ", 2));
        assertEquals("", formatter.joinArguments(
            new String[]{"one", "two", "three"}, " ", 4));
        assertEquals("one§c-two", formatter.joinArguments(
            new String[]{"one", "two"}, "&c-", 1));
    }
}
