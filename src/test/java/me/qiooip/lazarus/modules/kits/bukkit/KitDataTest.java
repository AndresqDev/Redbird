package me.qiooip.lazarus.modules.kits.bukkit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitDataTest {

    @Test
    void cancelsEditorSlotsExceptArmorRangeAndContentSlots() {
        KitData kit = new KitData();

        assertFalse(kit.shouldCancelEvent(0));
        assertFalse(kit.shouldCancelEvent(35));
        assertTrue(kit.shouldCancelEvent(36));
        assertTrue(kit.shouldCancelEvent(44));
        assertFalse(kit.shouldCancelEvent(45));
        assertFalse(kit.shouldCancelEvent(46));
        assertFalse(kit.shouldCancelEvent(47));
        assertFalse(kit.shouldCancelEvent(48));
        assertTrue(kit.shouldCancelEvent(49));
        assertTrue(kit.shouldCancelEvent(53));
        assertTrue(kit.shouldCancelEvent(54));
    }
}
