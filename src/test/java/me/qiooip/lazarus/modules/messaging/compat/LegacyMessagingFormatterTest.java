package me.qiooip.lazarus.modules.messaging.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMessagingFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyMessagingFormatterTest {

    @Test
    void joinsFromLegacyStartIndexAndTranslatesDelimiter() {
        LegacyMessagingFormatter formatter = new LegacyMessagingFormatter();

        assertEquals("one two three", formatter.joinArguments(
            new String[]{"one", "two", "three"}, " ", 1));
        assertEquals("two three", formatter.joinArguments(
            new String[]{"one", "two", "three"}, " ", 2));
        assertEquals("", formatter.joinArguments(
            new String[]{"one", "two"}, " ", 4));
        assertEquals("one§c-two§c-three", formatter.joinArguments(
            new String[]{"one", "two", "three"}, "&c-", 1));
    }
}
