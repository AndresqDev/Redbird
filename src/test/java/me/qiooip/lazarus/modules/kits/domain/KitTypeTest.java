package me.qiooip.lazarus.modules.kits.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KitTypeTest {

    @Test
    void resolvesExactNames() {
        assertEquals(KitType.NORMAL, KitType.fromName("NORMAL"));
        assertEquals(KitType.KITMAP, KitType.fromName("KITMAP"));
        assertEquals(KitType.SPECIAL, KitType.fromName("SPECIAL"));
    }

    @Test
    void rejectsUnknownOrDifferentlyCasedNamesLikeLegacy() {
        assertNull(KitType.fromName("normal"));
        assertNull(KitType.fromName("Normal"));
        assertNull(KitType.fromName(""));
        assertNull(KitType.fromName("UNKNOWN"));
        assertNull(KitType.fromName(" NORMAL "));
    }

    @Test
    void rejectsNullWithNullPointerExceptionLikeLegacy() {
        assertThrows(NullPointerException.class, () -> KitType.fromName(null));
    }
}
