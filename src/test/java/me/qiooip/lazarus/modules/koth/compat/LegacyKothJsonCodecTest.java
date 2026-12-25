package me.qiooip.lazarus.modules.koth.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyKothJsonCodec;
import me.qiooip.lazarus.games.koth.KothData;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyKothJsonCodecTest {

    @Test
    void serializesAndDeserializesThroughPluginGsonTypeToken() throws Exception {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls()
            .excludeFieldsWithModifiers(Modifier.TRANSIENT, Modifier.STATIC)
            .create();
        Lazarus plugin = mock(Lazarus.class);
        when(plugin.getGson()).thenReturn(gson);

        try {
            instanceField.set(null, plugin);
            LegacyKothJsonCodec codec = new LegacyKothJsonCodec();

            assertEquals("[]", codec.serialize(Collections.<KothData>emptyList()));
            List<KothData> parsed = codec.deserialize("[]");
            assertNotNull(parsed);
            assertTrue(parsed.isEmpty());
            verify(plugin, times(2)).getGson();
        } finally {
            instanceField.set(null, oldInstance);
        }
    }
}
