package me.qiooip.lazarus.modules.dtc.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcJsonCodec;
import me.qiooip.lazarus.games.dtc.DtcData;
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

class LegacyDtcJsonCodecTest {

    @Test
    void serializesLegacyFormatAndDelegatesToPluginGson() throws Exception {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls()
            .excludeFieldsWithModifiers(Modifier.TRANSIENT, Modifier.STATIC)
            .create();
        Lazarus plugin = mock(Lazarus.class);
        when(plugin.getGson()).thenReturn(gson);
        DtcData data = new DtcData();
        String expected = "{\n  \"location\": null\n}";

        try {
            instanceField.set(null, plugin);
            LegacyDtcJsonCodec codec = new LegacyDtcJsonCodec();

            assertEquals(expected, codec.serialize(data));
            DtcData parsed = codec.deserialize(expected);
            assertNotNull(parsed);
            assertNull(parsed.getLocation());
            assertNull(codec.deserialize("null"));
            verify(plugin, times(3)).getGson();
        } finally {
            instanceField.set(null, oldInstance);
        }
    }
}
