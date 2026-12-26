package me.qiooip.lazarus.modules.display.domain;

import org.junit.jupiter.api.Test;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PlaceholderTemplateTest {

    @Test
    void emptyTemplateReturnsNull() {
        assertNull(PlaceholderTemplate.parse("", "<x>"));
    }

    @Test
    void placeholderAtStartAppendsSuffixAfterValue() {
        Function<String, String> function = PlaceholderTemplate.parse("<kothName>&7: &c", "<kothName>");

        assertEquals("King&7: &c", function.apply("King"));
        assertEquals("Other&7: &c", function.apply("Other"));
    }

    @Test
    void placeholderInMiddleWrapsValue() {
        Function<String, String> function = PlaceholderTemplate.parse("&b<faction>&7: &c", "<faction>");

        assertEquals("&bTeam&7: &c", function.apply("Team"));
    }

    @Test
    void placeholderMissingReturnsPrefixAndValue() {
        Function<String, String> function = PlaceholderTemplate.parse("prefix-", "<x>");

        assertEquals("prefix-value", function.apply("value"));
    }

    @Test
    void repeatedPlaceholderUsesOnlySurroundingPartsAndPreservesLegacyReplaceAtStart() {
        Function<String, String> start = PlaceholderTemplate.parse("<x><x>tail", "<x>");
        Function<String, String> middle = PlaceholderTemplate.parse("a<x>b<x>c", "<x>");

        assertEquals("valuetail", start.apply("value"));
        assertEquals("avalueb", middle.apply("value"));
    }
}
