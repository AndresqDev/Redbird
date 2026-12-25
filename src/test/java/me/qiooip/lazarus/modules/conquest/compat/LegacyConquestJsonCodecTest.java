package me.qiooip.lazarus.modules.conquest.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestJsonCodec;
import me.qiooip.lazarus.games.conquest.ConquestData;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyConquestJsonCodecTest {

    @Test
    void serializesAndDeserializesThroughPluginGson() throws Exception {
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
            LegacyConquestJsonCodec codec = new LegacyConquestJsonCodec();
            ConquestData data = new ConquestData();

            String serialized = codec.serialize(data);
            assertEquals(serialized, gson.toJson(data, ConquestData.class));
            ConquestData decoded = codec.deserialize(serialized);
            assertNotNull(decoded);
            assertNotNull(decoded.getCuboids());
            assertNull(decoded.getCuboids().get(me.qiooip.lazarus.games.conquest.ZoneType.RED));
            assertNull(codec.deserialize("null"));
            verify(plugin, times(3)).getGson();
        } finally {
            instanceField.set(null, oldInstance);
        }
    }
}
