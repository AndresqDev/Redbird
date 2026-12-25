package me.qiooip.lazarus.modules.autosmelt.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltSotw;
import me.qiooip.lazarus.handlers.timer.SotwHandler;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyAutoSmeltSotwTest {

    @Test
    void checksLiveSotwHandlerState() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            SotwHandler sotw = mock(SotwHandler.class);
            when(lazarus.getSotwHandler()).thenReturn(sotw);
            when(sotw.isActive()).thenReturn(true, false);
            field.set(null, lazarus);
            LegacyAutoSmeltSotw adapter = new LegacyAutoSmeltSotw();

            assertTrue(adapter.isActive());
            assertFalse(adapter.isActive());
        } finally {
            field.set(null, old);
        }
    }
}
