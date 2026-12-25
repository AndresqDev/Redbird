package me.qiooip.lazarus.modules.king.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKingEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyKingFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyKingPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyKingRewards;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.games.king.event.KingKilledEvent;
import me.qiooip.lazarus.modules.king.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.king.support.TestBukkitServer;
import me.qiooip.lazarus.modules.king.support.TestKingPlayer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyKingAdaptersTest {

    @Test
    void formatterReadsLiveWorldNameAndLegacyDurationBranches() {
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;

        try {
            Language.WORLD_NAMES_OVERWORLD = "Over";
            World world = mock(World.class);
            when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
            when(world.getName()).thenReturn("world");
            Location location = new Location(world, 1.5D, 64.0D, -2.5D);
            LegacyKingFormatter formatter = new LegacyKingFormatter();

            assertEquals("1, 64, -3 (Over)", formatter.formatLocationWithWorld(location));
            assertEquals("Over", formatter.formatWorld(location));
            assertEquals("1, -3", formatter.formatLocationWithoutY(location));
            assertEquals("0.0s", formatter.formatDuration(0L));
            assertEquals("12.3s", formatter.formatDuration(12_300L));
            assertEquals("60.0s", formatter.formatDuration(59_999L));
            assertEquals("59.0s", formatter.formatDuration(59_000L));
            assertEquals("01:00", formatter.formatDuration(60_000L));
            assertEquals("59:59", formatter.formatDuration(3_599_000L));
            assertEquals("01:01:01", formatter.formatDuration(3_661_000L));
            assertEquals("01:00:00", formatter.formatDuration(3_600_000L));
        } finally {
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
        }
    }

    @Test
    void eventsFireFrozenEventAndBindKilledCallback() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            FakeListenerRegistrar listeners = new FakeListenerRegistrar();
            LegacyKingEvents events = new LegacyKingEvents(listeners);
            TestKingPlayer king = new TestKingPlayer("King");
            TestKingPlayer killer = new TestKingPlayer("Killer");
            List<Player> rewarded = new ArrayList<>();
            List<Player> kings = new ArrayList<>();

            events.bindKilledListener((eventKing, eventKiller) -> {
                kings.add(eventKing);
                rewarded.add(eventKiller);
            });

            assertEquals(1, listeners.registered.size());
            assertSame(events, listeners.registered.get(0));

            events.fireKingKilled(king.asPlayer(), killer.asPlayer());

            assertEquals(1, server.events().size());
            assertTrue(server.events().get(0) instanceof KingKilledEvent);
            KingKilledEvent event = (KingKilledEvent) server.events().get(0);
            assertSame(king.asPlayer(), event.getKing());
            assertSame(killer.asPlayer(), event.getKiller());

            events.onKingKilled(event);

            assertEquals(1, kings.size());
            assertSame(king.asPlayer(), kings.get(0));
            assertEquals(1, rewarded.size());
            assertSame(killer.asPlayer(), rewarded.get(0));

            events.unbindKilledListener();

            assertEquals(1, listeners.unregistered.size());
            assertSame(events, listeners.unregistered.get(0));
            events.onKingKilled(event);
            assertEquals(1, kings.size());
        }
    }

    @Test
    void rewardsDispatchConfiguredCommandsOnlyWhenEnabled() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            ConsoleCommandSender console = mock(ConsoleCommandSender.class);
            when(server.server().getConsoleSender()).thenReturn(console);
            when(server.server().dispatchCommand(any(org.bukkit.command.CommandSender.class), anyString()))
                .thenReturn(true);
            TestKingPlayer killer = new TestKingPlayer("Killer");
            boolean oldEnabled = Config.KILL_THE_KING_AUTO_REWARD_ENABLED;
            List<String> oldReward = Config.KILL_THE_KING_REWARD;

            try {
                Config.KILL_THE_KING_AUTO_REWARD_ENABLED = true;
                Config.KILL_THE_KING_REWARD = Arrays.asList("give <player> COOKIE 1", "say hi <player>");
                LegacyKingRewards rewards = new LegacyKingRewards();

                rewards.rewardKiller(killer.asPlayer());

                verify(server.server()).dispatchCommand(console, "give Killer COOKIE 1");
                verify(server.server()).dispatchCommand(console, "say hi Killer");

                Config.KILL_THE_KING_AUTO_REWARD_ENABLED = false;
                rewards.rewardKiller(killer.asPlayer());

                verify(server.server(), times(1)).dispatchCommand(console, "give Killer COOKIE 1");
                verify(server.server(), times(1)).dispatchCommand(console, "say hi Killer");
            } finally {
                Config.KILL_THE_KING_AUTO_REWARD_ENABLED = oldEnabled;
                Config.KILL_THE_KING_REWARD = oldReward;
            }
        }
    }

    @Test
    void playersLookupDelegatesToBukkitGetPlayer() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player player = mock(Player.class);
            when(server.server().getPlayer("King")).thenReturn(player);
            LegacyKingPlayers players = new LegacyKingPlayers();

            assertSame(player, players.findOnline("King"));
            assertEquals(null, players.findOnline("Ghost"));
        }
    }
}
