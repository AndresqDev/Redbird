package me.qiooip.lazarus.modules.staff.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaffItemTypeTest {

    @Test
    void lookupsAreCaseInsensitiveAndReturnNullWhenAllowed() {
        assertSame(StaffItemType.VANISH_ON, StaffItemType.getByName("vanish_on", true));
        assertSame(StaffItemType.RANDOM_TELEPORT, StaffItemType.getByName("Random_Teleport", true));
        assertSame(StaffItemType.FREEZE, StaffItemType.getByName("FREEZE", false));
        assertNull(StaffItemType.getByName("missing", false));
        assertNull(StaffItemType.getByName(null, false));
    }

    @Test
    void lookupFailureKeepsLegacyMessage() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> StaffItemType.getByName("missing", true));

        assertEquals("StaffItemType with name = missing doesn't exist!", error.getMessage());
    }

    @Test
    void entityInteractTypesMatchLegacy() {
        assertTrue(StaffItemType.INV_INSPECT.fireOnEntityInteract());
        assertTrue(StaffItemType.FREEZE.fireOnEntityInteract());
        for(StaffItemType type : StaffItemType.values()) {
            if(type == StaffItemType.INV_INSPECT || type == StaffItemType.FREEZE) continue;
            assertFalse(type.fireOnEntityInteract());
        }
    }
}
