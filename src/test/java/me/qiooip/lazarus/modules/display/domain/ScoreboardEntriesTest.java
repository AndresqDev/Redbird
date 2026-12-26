package me.qiooip.lazarus.modules.display.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ScoreboardEntriesTest {

    @Test
    void shortValueKeepsNameAndTruncatesTimeToSixteenChars() {
        ScoreboardEntry entry = ScoreboardEntries.create("Hello", "12345678901234567890");

        assertEquals("", entry.getPrefix());
        assertEquals("Hello", entry.getName());
        assertEquals("1234567890123456", entry.getSuffix());
    }

    @Test
    void valueUpToThirtyTwoSplitsPrefixAndLastSixteenChars() {
        ScoreboardEntry entry = ScoreboardEntries.create("12345678901234567890", "5s");

        assertEquals("1234", entry.getPrefix());
        assertEquals("5678901234567890", entry.getName());
        assertEquals("5s", entry.getSuffix());
    }

    @Test
    void longValueKeepsLastThirtyTwoCharsSplitInTwoSixteenParts() {
        ScoreboardEntry entry = ScoreboardEntries.create("abcdefghijklmnopqrstuvwxyz0123456789", "1m");

        assertEquals("efghijklmnopqrst", entry.getPrefix());
        assertEquals("uvwxyz0123456789", entry.getName());
        assertEquals("1m", entry.getSuffix());
    }

    @Test
    void entriesUseIdentityEqualityLikeLegacyModel() {
        ScoreboardEntry first = new ScoreboardEntry("", "same", "");
        ScoreboardEntry second = new ScoreboardEntry("", "same", "");
        ScoreboardEntry third = first;

        assertNotEquals(first, second);
        assertSame(first, third);
        assertEquals(first, third);
    }
}
