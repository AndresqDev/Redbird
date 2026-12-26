package me.qiooip.lazarus.modules.factions.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsJsonFiles;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.ChatType;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SpawnFaction;
import me.qiooip.lazarus.modules.factions.api.FactionsLoadResult;
import me.qiooip.lazarus.modules.factions.storage.JsonFactionsStorage;
import me.qiooip.lazarus.modules.factions.support.TestBukkitServer;
import me.qiooip.lazarus.utils.GsonUtils;
import me.qiooip.lazarus.utils.gson.FactionTypeAdapter;
import me.qiooip.lazarus.utils.gson.LocationTypeAdapter;
import me.qiooip.lazarus.utils.gson.PlayerTypeAdapter;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyFactionsJsonPersistenceTest {

    @Test
    void jsonStorageRoundTripsFactionsAndPlayersPreservingFieldsAndQuirks(@TempDir Path tempDir) throws Exception {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            World world = mock(World.class);
            when(world.getName()).thenReturn("world");
            when(bukkit.server().getWorld("world")).thenReturn(world);
            LegacyFactionsJsonFiles files = new LegacyFactionsJsonFiles(tempDir.toFile());
            assertTrue(Files.exists(tempDir.resolve("factions.json")));
            assertTrue(Files.exists(tempDir.resolve("players.json")));
            assertNull(files.readFactions());
            assertNull(files.readPlayers());
            Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls()
                .enableComplexMapKeySerialization()
                .excludeFieldsWithModifiers(Modifier.TRANSIENT, Modifier.STATIC)
                .registerTypeAdapter(GsonUtils.PLAYER_TYPE, new PlayerTypeAdapter())
                .registerTypeAdapter(GsonUtils.FACTION_TYPE, new FactionTypeAdapter())
                .registerTypeAdapter(Location.class, new LocationTypeAdapter())
                .create();
            LegacyFactionsJsonCodec codec = new LegacyFactionsJsonCodec(() -> gson);
            JsonFactionsStorage storage = new JsonFactionsStorage(files, codec);

            PlayerFaction team = new PlayerFaction("Team");
            UUID teamId = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
            team.setId(teamId);
            team.setDtrOnLoad(2.25D);
            team.setAnnouncement("announce");
            team.setBalance(15);
            team.setLives(3);
            team.setPoints(8);
            team.setKills(4);
            team.setKothsCapped(2);
            team.setHome(new Location(world, 1.5D, 64D, -2.5D, 90F, -10F));
            team.setOpen(true);
            team.setAutoRevive(true);
            team.setFriendlyFire(true);
            UUID ally = UUID.fromString("00000000-0000-0000-0000-0000000000b2");
            team.setAllies(new ArrayList<>(Arrays.asList(ally)));
            SpawnFaction spawn = new SpawnFaction();
            spawn.setId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
            spawn.setDeathban(false);
            spawn.setSafezone(true);
            spawn.setEnderpearls(true);
            spawn.setAbilities(true);
            Map<UUID, Faction> factions = new LinkedHashMap<>();
            factions.put(team.getId(), team);
            factions.put(spawn.getId(), spawn);
            UUID memberId = UUID.fromString("00000000-0000-0000-0000-0000000000c3");
            FactionPlayer member = new FactionPlayer();
            member.setUuid(memberId);
            member.setFactionId(teamId);
            member.setRole(Role.CO_LEADER);
            member.setChatType(ChatType.ALLY);
            Map<UUID, FactionPlayer> players = new LinkedHashMap<>();
            players.put(memberId, member);

            assertTrue(storage.writeFactions(factions));
            assertTrue(storage.writePlayers(players));

            String factionsJson = new String(Files.readAllBytes(tempDir.resolve("factions.json")),
                StandardCharsets.UTF_8);
            JsonArray array = new JsonParser().parse(factionsJson).getAsJsonArray();
            assertEquals(2, array.size());
            JsonObject teamEntry = array.get(0).getAsJsonObject();
            assertEquals("PlayerFaction", teamEntry.get("type").getAsString());
            JsonObject teamData = teamEntry.getAsJsonObject("data");
            assertEquals("Team", teamData.get("name").getAsString());
            assertFalse(teamData.has("members"));
            assertFalse(teamData.has("playerInvitations"));
            assertFalse(teamData.has("claims"));
            assertTrue(teamData.get("home").getAsJsonPrimitive().isString());
            assertEquals("SpawnFaction", array.get(1).getAsJsonObject().get("type").getAsString());

            JsonFactionsStorage reloadedStorage = new JsonFactionsStorage(new LegacyFactionsJsonFiles(tempDir.toFile()),
                new LegacyFactionsJsonCodec(() -> gson));
            FactionsLoadResult<Faction> loadedFactions = reloadedStorage.loadFactions();
            assertTrue(loadedFactions.isAnnounceLoaded());
            assertEquals(2, loadedFactions.getEntries().size());
            PlayerFaction loadedTeam = assertInstanceOf(PlayerFaction.class, loadedFactions.getEntries().get(teamId));
            assertEquals("Team", loadedTeam.getName());
            assertEquals(2.25D, loadedTeam.getDtr());
            assertEquals("announce", loadedTeam.getAnnouncement());
            assertEquals(15, loadedTeam.getBalance());
            assertEquals(3, loadedTeam.getLives());
            assertEquals(8, loadedTeam.getPoints());
            assertEquals(4, loadedTeam.getKills());
            assertEquals(2, loadedTeam.getKothsCapped());
            assertEquals(1.5D, loadedTeam.getHome().getX());
            assertEquals(64D, loadedTeam.getHome().getY());
            assertEquals(-2.5D, loadedTeam.getHome().getZ());
            assertEquals(90F, loadedTeam.getHome().getYaw());
            assertEquals(-10F, loadedTeam.getHome().getPitch());
            assertTrue(loadedTeam.isOpen());
            assertTrue(loadedTeam.isAutoRevive());
            assertTrue(loadedTeam.isFriendlyFire());
            assertEquals(Arrays.asList(ally), loadedTeam.getAllies());
            assertTrue(loadedTeam.getMembers().isEmpty());
            SpawnFaction loadedSpawn = assertInstanceOf(SpawnFaction.class,
                loadedFactions.getEntries().get(spawn.getId()));
            assertEquals("Spawn", loadedSpawn.getName());
            assertFalse(loadedSpawn.isDeathban());
            assertTrue(loadedSpawn.isSafezone());
            assertEquals("§a", loadedSpawn.getColor());

            FactionsLoadResult<FactionPlayer> loadedPlayers = reloadedStorage.loadPlayers();
            assertTrue(loadedPlayers.isAnnounceLoaded());
            assertTrue(loadedPlayers.retainsEntriesWithoutFaction());
            FactionPlayer loadedMember = loadedPlayers.getEntries().get(memberId);
            assertEquals(memberId, loadedMember.getUuid());
            assertEquals(teamId, loadedMember.getFactionId());
            assertEquals(Role.CO_LEADER, loadedMember.getRole());
            assertEquals(ChatType.ALLY, loadedMember.getChatType());

            reloadedStorage.deletePlayers();
            assertFalse(Files.exists(tempDir.resolve("players.json")));
            assertNull(files.readPlayers());
        }
    }
}
