package me.qiooip.lazarus.modules.leaderboard.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardLog;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.event.FactionDataChangeEvent;
import me.qiooip.lazarus.factions.event.FactionDataType;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionRenameEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.handlers.leaderboard.event.LeaderboardUpdateEvent;
import me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType;
import me.qiooip.lazarus.modules.leaderboard.api.FactionBoardType;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardEventListener;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactionSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardPlayerSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import me.qiooip.lazarus.modules.leaderboard.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.leaderboard.support.TestBukkitServer;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.event.PlayerUsernameChangeEvent;
import me.qiooip.lazarus.userdata.event.UserdataValueChangeEvent;
import me.qiooip.lazarus.userdata.event.UserdataValueType;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyLeaderboardAdaptersTest {

    private static UUID id(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void logAdapterDelegatesToPluginLog() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            Lazarus plugin = mock(Lazarus.class);
            field.set(null, plugin);

            new LegacyLeaderboardLog().log("- &cDeleted all leaderboards.");

            verify(plugin).log("- &cDeleted all leaderboards.");
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void factionsAdapterReturnsOnlyPlayerFactionsInIterationOrder() throws Exception {
        Field field = FactionsManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            FactionsManager manager = mock(FactionsManager.class);
            field.set(null, manager);
            Map<UUID, Faction> factions = new LinkedHashMap<>();
            Faction system = mock(Faction.class);
            PlayerFaction first = mock(PlayerFaction.class);
            PlayerFaction second = mock(PlayerFaction.class);
            UUID firstId = id("First");
            UUID secondId = id("Second");
            when(first.getId()).thenReturn(firstId);
            when(first.getName()).thenReturn("FirstFaction");
            when(first.getKills()).thenReturn(1);
            when(first.getPoints()).thenReturn(2);
            when(first.getBalance()).thenReturn(3);
            when(first.getKothsCapped()).thenReturn(4);
            when(second.getId()).thenReturn(secondId);
            when(second.getName()).thenReturn("SecondFaction");
            when(second.getKills()).thenReturn(5);
            when(second.getPoints()).thenReturn(6);
            when(second.getBalance()).thenReturn(7);
            when(second.getKothsCapped()).thenReturn(8);
            factions.put(id("System"), system);
            factions.put(firstId, first);
            factions.put(secondId, second);
            when(manager.getFactions()).thenReturn(factions);

            List<LeaderboardFactionSnapshot> snapshots = new LegacyLeaderboardFactions().getPlayerFactions();

            assertEquals(2, snapshots.size());
            LeaderboardFactionSnapshot firstSnapshot = snapshots.get(0);
            assertEquals(firstId, firstSnapshot.getId());
            assertEquals("FirstFaction", firstSnapshot.getName());
            assertEquals(1, firstSnapshot.getKills());
            assertEquals(2, firstSnapshot.getPoints());
            assertEquals(3, firstSnapshot.getBalance());
            assertEquals(4, firstSnapshot.getKothsCapped());
            LeaderboardFactionSnapshot secondSnapshot = snapshots.get(1);
            assertEquals(secondId, secondSnapshot.getId());
            assertEquals("SecondFaction", secondSnapshot.getName());
            assertEquals(5, secondSnapshot.getKills());
            assertEquals(6, secondSnapshot.getPoints());
            assertEquals(7, secondSnapshot.getBalance());
            assertEquals(8, secondSnapshot.getKothsCapped());
        } finally {
            field.set(null, old);
        }
    }

    private static final class RecordingListener implements LeaderboardEventListener {

        private LeaderboardPlayerSnapshot playerSnapshot;
        private String playerNewName;
        private UUID playerValueId;
        private String playerValueName;
        private PlayerBoardType playerType;
        private int playerValue;
        private LeaderboardFactionSnapshot factionSnapshot;
        private String factionNewName;
        private UUID factionValueId;
        private String factionValueName;
        private FactionBoardType factionType;
        private int factionValue;
        private UUID disbandedId;

        @Override
        public void onPlayerUsernameChange(LeaderboardPlayerSnapshot snapshot, String newName) {
            this.playerSnapshot = snapshot;
            this.playerNewName = newName;
        }

        @Override
        public void onPlayerValueChange(UUID playerId, String playerName, PlayerBoardType type, int newValue) {
            this.playerValueId = playerId;
            this.playerValueName = playerName;
            this.playerType = type;
            this.playerValue = newValue;
        }

        @Override
        public void onFactionRename(LeaderboardFactionSnapshot snapshot, String newName) {
            this.factionSnapshot = snapshot;
            this.factionNewName = newName;
        }

        @Override
        public void onFactionValueChange(UUID factionId, String factionName, FactionBoardType type,
                                         int newValue) {
            this.factionValueId = factionId;
            this.factionValueName = factionName;
            this.factionType = type;
            this.factionValue = newValue;
        }

        @Override
        public void onFactionDisband(UUID factionId) {
            this.disbandedId = factionId;
        }
    }

    @Test
    void eventsBindUnbindMapUserdataAndFactionEventsAndFireLegacyUpdates() throws Exception {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Field lazarusField = Lazarus.class.getDeclaredField("instance");
            lazarusField.setAccessible(true);
            Object oldLazarus = lazarusField.get(null);

            try {
                Lazarus plugin = mock(Lazarus.class);
                lazarusField.set(null, plugin);
                doAnswer(invocation -> {
                    ((Runnable) invocation.getArgument(1)).run();
                    return null;
                }).when(server.scheduler()).runTaskAsynchronously(any(Plugin.class), any(Runnable.class));
                FakeListenerRegistrar registrar = new FakeListenerRegistrar();
                LegacyLeaderboardEvents events = new LegacyLeaderboardEvents(registrar);
                RecordingListener listener = new RecordingListener();

                events.bind(listener);
                assertEquals(Arrays.asList(events), registrar.registered);
                assertSame(events, registrar.registered.get(0));

                UUID playerId = id("Player");
                Userdata userdata = mock(Userdata.class);
                when(userdata.getUuid()).thenReturn(playerId);
                when(userdata.getName()).thenReturn("Player");
                when(userdata.getKills()).thenReturn(1);
                when(userdata.getDeaths()).thenReturn(2);
                when(userdata.getBalance()).thenReturn(3);
                when(userdata.getHighestKillstreak()).thenReturn(4);
                PlayerUsernameChangeEvent usernameEvent = mock(PlayerUsernameChangeEvent.class);
                when(usernameEvent.getUserdata()).thenReturn(userdata);
                when(usernameEvent.getNewName()).thenReturn("NewPlayer");

                events.onPlayerUsernameChange(usernameEvent);

                assertEquals(playerId, listener.playerSnapshot.getUuid());
                assertEquals("Player", listener.playerSnapshot.getName());
                assertEquals(1, listener.playerSnapshot.getKills());
                assertEquals(2, listener.playerSnapshot.getDeaths());
                assertEquals(3, listener.playerSnapshot.getBalance());
                assertEquals(4, listener.playerSnapshot.getHighestKillstreak());
                assertEquals("NewPlayer", listener.playerNewName);

                UserdataValueType[] valueTypes = {UserdataValueType.KILLS, UserdataValueType.DEATHS,
                    UserdataValueType.BALANCE, UserdataValueType.HIGHEST_KILLSTREAK};
                PlayerBoardType[] playerTypes = {PlayerBoardType.KILLS, PlayerBoardType.DEATHS,
                    PlayerBoardType.BALANCE, PlayerBoardType.KILLSTREAK};
                for(int index = 0; index < valueTypes.length; index++) {
                    UserdataValueChangeEvent valueEvent = mock(UserdataValueChangeEvent.class);
                    when(valueEvent.getUserdata()).thenReturn(userdata);
                    when(valueEvent.getType()).thenReturn(valueTypes[index]);
                    when(valueEvent.getNewValue()).thenReturn(40 + index);
                    events.onUserdataValueChange(valueEvent);
                    assertEquals(playerId, listener.playerValueId);
                    assertEquals("Player", listener.playerValueName);
                    assertEquals(playerTypes[index], listener.playerType);
                    assertEquals(40 + index, listener.playerValue);
                }

                PlayerFaction faction = mock(PlayerFaction.class);
                UUID factionId = id("Faction");
                when(faction.getId()).thenReturn(factionId);
                when(faction.getName()).thenReturn("Faction");
                when(faction.getKills()).thenReturn(11);
                when(faction.getPoints()).thenReturn(12);
                when(faction.getBalance()).thenReturn(13);
                when(faction.getKothsCapped()).thenReturn(14);
                FactionRenameEvent renameEvent = mock(FactionRenameEvent.class);
                when(renameEvent.getFaction()).thenReturn(faction);
                when(renameEvent.getNewName()).thenReturn("NewFaction");
                events.onFactionRename(renameEvent);

                assertEquals(factionId, listener.factionSnapshot.getId());
                assertEquals("Faction", listener.factionSnapshot.getName());
                assertEquals(11, listener.factionSnapshot.getKills());
                assertEquals(12, listener.factionSnapshot.getPoints());
                assertEquals(13, listener.factionSnapshot.getBalance());
                assertEquals(14, listener.factionSnapshot.getKothsCapped());
                assertEquals("NewFaction", listener.factionNewName);

                Faction systemFaction = mock(Faction.class);
                FactionRenameEvent systemRename = mock(FactionRenameEvent.class);
                when(systemRename.getFaction()).thenReturn(systemFaction);
                events.onFactionRename(systemRename);
                FactionDisbandEvent systemDisband = mock(FactionDisbandEvent.class);
                when(systemDisband.getFaction()).thenReturn(systemFaction);
                events.onFactionDisband(systemDisband);
                assertEquals(factionId, listener.factionSnapshot.getId());
                assertEquals(null, listener.disbandedId);

                FactionDataType[] dataTypes = {FactionDataType.KILLS, FactionDataType.POINTS,
                    FactionDataType.BALANCE, FactionDataType.KOTHS_CAPPED};
                FactionBoardType[] factionTypes = {FactionBoardType.KILLS, FactionBoardType.POINTS,
                    FactionBoardType.BALANCE, FactionBoardType.KOTHS_CAPPED};
                for(int index = 0; index < dataTypes.length; index++) {
                    FactionDataChangeEvent dataEvent = mock(FactionDataChangeEvent.class);
                    when(dataEvent.getFaction()).thenReturn(faction);
                    when(dataEvent.getType()).thenReturn(dataTypes[index]);
                    when(dataEvent.getNewValue()).thenReturn(60 + index);
                    events.onFactionDataChange(dataEvent);
                    assertEquals(factionId, listener.factionValueId);
                    assertEquals("Faction", listener.factionValueName);
                    assertEquals(factionTypes[index], listener.factionType);
                    assertEquals(60 + index, listener.factionValue);
                }

                FactionDisbandEvent disbandEvent = mock(FactionDisbandEvent.class);
                when(disbandEvent.getFaction()).thenReturn(faction);
                events.onFactionDisband(disbandEvent);
                assertEquals(factionId, listener.disbandedId);

                LeaderboardType legacyType = mock(LeaderboardType.class);
                when(legacyType.getHologramType()).thenReturn(null);
                events.fireUpdate(legacyType);
                assertEquals(1, server.events().size());
                LeaderboardUpdateEvent fired = (LeaderboardUpdateEvent) server.events().get(0);
                assertEquals(null, fired.getType());

                events.unbind();
                assertEquals(Arrays.asList(events), registrar.unregistered);
                events.onPlayerUsernameChange(usernameEvent);
                assertEquals("NewPlayer", listener.playerNewName);
                assertEquals(1, server.events().size());
            } finally {
                lazarusField.set(null, oldLazarus);
            }
        }
    }
}
