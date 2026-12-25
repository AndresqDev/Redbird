package me.qiooip.lazarus.modules.leaderboard.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardJsonCodec;
import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.entry.UuidCacheEntry;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyLeaderboardJsonCodecTest {

    @Test
    void delegatesToPluginGsonForPlayersAndFactions() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        Gson gson = new GsonBuilder().serializeNulls().enableComplexMapKeySerialization().create();

        try {
            Lazarus plugin = mock(Lazarus.class);
            when(plugin.getGson()).thenReturn(gson);
            field.set(null, plugin);
            LegacyLeaderboardJsonCodec codec = new LegacyLeaderboardJsonCodec();
            UUID playerId = UUID.nameUUIDFromBytes("Alice".getBytes(StandardCharsets.UTF_8));
            PlayerCacheHolder players = new PlayerCacheHolder();
            players.getTopKills().add(new UuidCacheEntry<>(playerId, "Alice", 10, 1L));
            String playersJson = codec.serialize(players, PlayerCacheHolder.class);
            assertTrue(playersJson.contains("\"topKills\""));
            assertTrue(playersJson.contains("\"Alice\""));
            assertTrue(playersJson.contains("\"value\":10"));
            PlayerCacheHolder loadedPlayers = codec.deserialize(playersJson, PlayerCacheHolder.class);
            UuidCacheEntry<Integer> loadedPlayer = loadedPlayers.getTopKills().first();
            assertEquals(playerId, loadedPlayer.getKey());
            assertEquals("Alice", loadedPlayer.getName());
            assertEquals(10, loadedPlayer.getValue());
            assertEquals(1L, loadedPlayer.getTimestamp());

            UUID factionId = UUID.nameUUIDFromBytes("Faction".getBytes(StandardCharsets.UTF_8));
            FactionCacheHolder factions = new FactionCacheHolder();
            factions.getTopPoints().add(new UuidCacheEntry<>(factionId, "Faction", 42, 2L));
            String factionsJson = codec.serialize(factions, FactionCacheHolder.class);
            assertTrue(factionsJson.contains("\"topPoints\""));
            FactionCacheHolder loadedFactions = codec.deserialize(factionsJson, FactionCacheHolder.class);
            UuidCacheEntry<Integer> loadedFaction = loadedFactions.getTopPoints().first();
            assertEquals(factionId, loadedFaction.getKey());
            assertEquals("Faction", loadedFaction.getName());
            assertEquals(42, loadedFaction.getValue());
            assertEquals(2L, loadedFaction.getTimestamp());

            assertNull(codec.deserialize("null", PlayerCacheHolder.class));
            assertThrows(JsonSyntaxException.class, () -> codec.deserialize("{bad", PlayerCacheHolder.class));
            verify(plugin, times(6)).getGson();
        } finally {
            field.set(null, old);
        }
    }
}
