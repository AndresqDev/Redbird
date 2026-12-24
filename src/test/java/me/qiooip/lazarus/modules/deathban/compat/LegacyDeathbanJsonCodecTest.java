package me.qiooip.lazarus.modules.deathban.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathbanJsonCodec;
import me.qiooip.lazarus.deathban.Deathban;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyDeathbanJsonCodecTest {

    @Test
    void serializesLegacyMapFormatAndDelegatesToPluginGson() throws Exception {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls()
            .enableComplexMapKeySerialization()
            .excludeFieldsWithModifiers(Modifier.TRANSIENT, Modifier.STATIC)
            .create();
        Lazarus plugin = mock(Lazarus.class);
        when(plugin.getGson()).thenReturn(gson);
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000001");
        Deathban deathban = new Deathban();
        deathban.setBannedUntil(123456L);
        deathban.setReason("Killed");
        deathban.setLocation("world:1,64,2");
        Map<UUID, Deathban> map = new LinkedHashMap<>();
        map.put(uuid, deathban);
        String expected = "{\n"
            + "  \"00000000-0000-0000-0000-000000000001\": {\n"
            + "    \"bannedUntil\": 123456,\n"
            + "    \"reason\": \"Killed\",\n"
            + "    \"location\": \"world:1,64,2\"\n"
            + "  }\n"
            + "}";

        try {
            instanceField.set(null, plugin);
            LegacyDeathbanJsonCodec codec = new LegacyDeathbanJsonCodec();

            assertEquals(expected, codec.serialize(map));
            Map<UUID, Deathban> parsed = codec.deserialize(expected);
            assertNotNull(parsed.get(uuid));
            assertEquals(123456L, parsed.get(uuid).getBannedUntil());
            assertEquals("Killed", parsed.get(uuid).getReason());
            assertEquals("world:1,64,2", parsed.get(uuid).getLocation());
            verify(plugin, times(2)).getGson();
        } finally {
            instanceField.set(null, oldInstance);
        }
    }
}
