package me.qiooip.lazarus.modules.restore.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyRestoreJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyRestoreTypeAdapter;
import me.qiooip.lazarus.modules.restore.api.InventoryData;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyRestoreJsonCodecTest {

    @Test
    void serializesAndDeserializesThroughPluginGsonAdapter() throws Exception {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls()
            .registerTypeAdapter(InventoryData.class, new LegacyRestoreTypeAdapter())
            .create();
        Lazarus plugin = mock(Lazarus.class);
        when(plugin.getGson()).thenReturn(gson);
        InventoryData data = new InventoryData(new ItemStack[0], new ItemStack[0]);

        try {
            instanceField.set(null, plugin);
            LegacyRestoreJsonCodec codec = new LegacyRestoreJsonCodec();

            String serialized = codec.serialize(data);
            JsonObject parsed = new JsonParser().parse(serialized).getAsJsonObject();
            assertEquals("", parsed.get("contents").getAsString());
            assertEquals("", parsed.get("armor").getAsString());
            assertEquals(2, parsed.entrySet().size());

            InventoryData decoded = codec.deserialize("{\"contents\":\"\",\"armor\":\"\"}");
            assertNotNull(decoded);
            assertNotNull(decoded.getContents());
            assertNotNull(decoded.getArmor());
            assertEquals(0, decoded.getContents().length);
            assertEquals(0, decoded.getArmor().length);

            InventoryData missing = codec.deserialize("{}");
            assertNotNull(missing);
            assertEquals(0, missing.getContents().length);
            assertEquals(0, missing.getArmor().length);
            verify(plugin, times(3)).getGson();
        } finally {
            instanceField.set(null, oldInstance);
        }
    }

    @Test
    void typeAdapterSerializesNullArraysAsEmptyStringsAndRejectsExplicitNulls() {
        Gson gson = new GsonBuilder()
            .registerTypeAdapter(InventoryData.class, new LegacyRestoreTypeAdapter())
            .create();
        InventoryData data = new InventoryData(null, null);

        JsonObject serialized = gson.toJsonTree(data, InventoryData.class).getAsJsonObject();

        assertEquals("", serialized.get("contents").getAsString());
        assertEquals("", serialized.get("armor").getAsString());
        assertThrows(UnsupportedOperationException.class,
            () -> gson.fromJson("{\"contents\":null,\"armor\":null}", InventoryData.class));
    }
}
