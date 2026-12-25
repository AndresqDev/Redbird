package me.qiooip.lazarus.modules.dtc.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcLocationFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcRewards;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.games.dtc.event.DtcDestroyedEvent;
import me.qiooip.lazarus.games.dtc.event.DtcStartEvent;
import me.qiooip.lazarus.games.dtc.event.DtcStopEvent;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.dtc.support.TestBukkitServer;
import me.qiooip.lazarus.modules.dtc.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyDtcAdaptersTest {

    @Test
    void locationFormatterReadsLiveWorldNameAndLegacyDurationFormat() {
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;

        try {
            Language.WORLD_NAMES_OVERWORLD = "Over";
            World world = mock(World.class);
            when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
            when(world.getName()).thenReturn("world");
            Location location = new Location(world, 1.5D, 64.0D, -2.5D);
            LegacyDtcLocationFormatter formatter = new LegacyDtcLocationFormatter();

            assertEquals("1, 64, -3 (Over)", formatter.formatLocation(location));
            assertEquals("1 minute 30 seconds", formatter.formatDurationWords(90_000L));
            assertEquals("0 seconds", formatter.formatDurationWords(0L));
        } finally {
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
        }
    }

    @Test
    void eventsFireFrozenEventClassesAndBindDestroyedCallback() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            FakeListenerRegistrar listeners = new FakeListenerRegistrar();
            LegacyDtcEvents events = new LegacyDtcEvents(listeners);
            DtcData data = new DtcData();
            Player winner = mock(Player.class);
            List<Player> rewarded = new ArrayList<>();

            events.bindDestroyedListener(rewarded::add);

            assertEquals(1, listeners.registered.size());
            assertSame(events, listeners.registered.get(0));

            events.fireStart(data);
            events.fireStop(data);
            events.fireDestroyed(data, winner);

            assertEquals(3, server.events().size());
            assertTrue(server.events().get(0) instanceof DtcStartEvent);
            assertSame(data, ((DtcStartEvent) server.events().get(0)).getDtc());
            assertTrue(server.events().get(1) instanceof DtcStopEvent);
            assertSame(data, ((DtcStopEvent) server.events().get(1)).getDtc());
            assertTrue(server.events().get(2) instanceof DtcDestroyedEvent);
            assertSame(data, ((DtcDestroyedEvent) server.events().get(2)).getDtc());
            assertSame(winner, ((DtcDestroyedEvent) server.events().get(2)).getWinner());

            events.onDtcDestroyed((DtcDestroyedEvent) server.events().get(2));
            assertEquals(1, rewarded.size());
            assertSame(winner, rewarded.get(0));

            events.unbindDestroyedListener();

            assertEquals(1, listeners.unregistered.size());
            assertSame(events, listeners.unregistered.get(0));
            events.onDtcDestroyed((DtcDestroyedEvent) server.events().get(2));
            assertEquals(1, rewarded.size());
        }
    }

    @Test
    void rewardsGiveDtcLootAndFactionPointsWhenFactionExists() throws Exception {
        Field lazarusField = Lazarus.class.getDeclaredField("instance");
        lazarusField.setAccessible(true);
        Object oldLazarus = lazarusField.get(null);
        Field factionsField = FactionsManager.class.getDeclaredField("instance");
        factionsField.setAccessible(true);
        Object oldFactions = factionsField.get(null);
        int oldPoints = Config.FACTION_TOP_DTC_DESTROY;

        try {
            Lazarus plugin = mock(Lazarus.class);
            LootApi lootApi = mock(LootApi.class);
            LootData lootData = mock(LootData.class);
            FactionsManager factions = mock(FactionsManager.class);
            Player winner = mock(Player.class);
            PlayerFaction faction = mock(PlayerFaction.class);
            when(plugin.getLootManager()).thenReturn(lootApi);
            when(lootApi.getLootByName("DTC")).thenReturn(lootData);
            when(factions.getPlayerFaction(winner)).thenReturn(faction);
            Config.FACTION_TOP_DTC_DESTROY = 30;
            lazarusField.set(null, plugin);
            factionsField.set(null, factions);
            LegacyDtcRewards rewards = new LegacyDtcRewards();

            rewards.rewardDtcDestroy(winner);

            verify(lootData).handleRewards(winner);
            verify(faction).incrementPoints(30);

            when(factions.getPlayerFaction(winner)).thenReturn(null);

            rewards.rewardDtcDestroy(winner);

            verify(lootData, org.mockito.Mockito.times(2)).handleRewards(winner);
        } finally {
            lazarusField.set(null, oldLazarus);
            factionsField.set(null, oldFactions);
            Config.FACTION_TOP_DTC_DESTROY = oldPoints;
        }
    }
}
