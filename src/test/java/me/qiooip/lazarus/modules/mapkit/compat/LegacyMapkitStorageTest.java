package me.qiooip.lazarus.modules.mapkit.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyMapkitStorage;
import me.qiooip.lazarus.config.ConfigFile;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyMapkitStorageTest {

    @Test
    void loadAndSaveDelegateToUtilitiesFile() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ConfigFile utilities = mock(ConfigFile.class);
            when(lazarus.getUtilitiesFile()).thenReturn(utilities);
            when(utilities.getString("MAPKIT_ITEMS")).thenReturn("payload");
            field.set(null, lazarus);
            LegacyMapkitStorage storage = new LegacyMapkitStorage();

            assertEquals("payload", storage.load());
            verify(utilities).getString("MAPKIT_ITEMS");

            storage.save("encoded");
            InOrder order = inOrder(utilities);
            order.verify(utilities).set("MAPKIT_ITEMS", "encoded");
            order.verify(utilities).save();
        } finally {
            field.set(null, old);
        }
    }
}
