package me.qiooip.lazarus.modules.deathban.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathbanLives;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathbanServer;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.deathban.event.PlayerDeathbanEvent;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent;
import me.qiooip.lazarus.handlers.restore.InventoryRestoreManager;
import me.qiooip.lazarus.handlers.timer.EotwHandler;
import me.qiooip.lazarus.modules.deathban.support.TestBukkitServer;
import me.qiooip.lazarus.modules.deathban.support.TestDeathbanPlayer;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyDeathbanAdaptersTest {

    @Test
    void livesDelegateToProfilesUserdataByOfflinePlayerAndUuid() {
        ProfilesApi profiles = mock(ProfilesApi.class);
        Userdata playerData = mock(Userdata.class);
        Userdata uuidData = mock(Userdata.class);
        TestDeathbanPlayer player = new TestDeathbanPlayer("Player");
        UUID uuid = player.getUniqueId();
        when(profiles.getUserdata((org.bukkit.OfflinePlayer) player.asPlayer())).thenReturn(playerData);
        when(profiles.getUserdata(uuid)).thenReturn(uuidData);
        LegacyDeathbanLives lives = new LegacyDeathbanLives(profiles);

        when(playerData.getLives()).thenReturn(3);
        when(uuidData.getLives()).thenReturn(5);
        assertEquals(3, lives.getLives(player.asPlayer()));
        assertEquals(5, lives.getLives(uuid));

        lives.addLives(player.asPlayer(), 2);
        verify(playerData).addLives(2);
        lives.setLives(player.asPlayer(), 7);
        verify(playerData).setLives(7);
        lives.subtractLives(player.asPlayer(), 1);
        verify(playerData).subtractLives(1);
        lives.subtractLives(uuid, 2);
        verify(uuidData).subtractLives(2);
    }

    @Test
    void serverDelegatesLocationsOfflinePlayersLogsAndSchedulers() throws Exception {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;

        try(TestBukkitServer server = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            when(plugin.log(any(String.class))).thenReturn(null);
            instanceField.set(null, plugin);
            Language.WORLD_NAMES_OVERWORLD = "Over";
            Plugin bukkitPlugin = mock(Plugin.class);
            LegacyDeathbanServer adapter = new LegacyDeathbanServer(bukkitPlugin);
            World world = mock(World.class);
            when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
            Location location = new Location(world, 1.5D, 64.0D, -2.5D);

            assertEquals("1, 64, -3 (Over)", adapter.formatLocation(location));

            TestDeathbanPlayer offline = new TestDeathbanPlayer("Offline");
            when(server.server().getOfflinePlayer("Offline")).thenReturn(offline.asPlayer());
            assertEquals(offline.asPlayer(), adapter.findOfflinePlayer("Offline"));

            adapter.logLoaded(4);
            adapter.logSaved(5);
            adapter.logDeleted(6);
            verify(plugin).log("- &7Loaded &a4 &7deathbans.");
            verify(plugin).log("- &7Saved &a5 &7deathbans.");
            verify(plugin).log("- &cDeleted &e6 &7cdeathbans.");

            Runnable task = mock(Runnable.class);
            adapter.runSyncLater(task, 20L);
            adapter.runAsync(task);
            verify(server.scheduler()).runTaskLater(bukkitPlugin, task, 20L);
            verify(server.scheduler()).runTaskAsynchronously(bukkitPlugin, task);
        } finally {
            instanceField.set(null, oldInstance);
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
        }
    }

    @Test
    void serverDelegatesFactionInventoryEotwEventsAndKick() throws Exception {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Field lazarusField = Lazarus.class.getDeclaredField("instance");
            lazarusField.setAccessible(true);
            Object oldLazarus = lazarusField.get(null);
            Field claimField = ClaimManager.class.getDeclaredField("instance");
            claimField.setAccessible(true);
            Object oldClaim = claimField.get(null);
            Lazarus plugin = mock(Lazarus.class);
            InventoryRestoreManager restore = mock(InventoryRestoreManager.class);
            EotwHandler eotw = mock(EotwHandler.class);
            when(plugin.getInventoryRestoreManager()).thenReturn(restore);
            when(plugin.getEotwHandler()).thenReturn(eotw);
            ClaimManager claims = mock(ClaimManager.class);
            Faction faction = mock(Faction.class);
            TestDeathbanPlayer player = new TestDeathbanPlayer("Player");
            when(claims.getFactionAt(player.asPlayer())).thenReturn(faction);
            when(faction.isDeathban()).thenReturn(true);
            when(eotw.isActive()).thenReturn(true);

            try {
                lazarusField.set(null, plugin);
                claimField.set(null, claims);
                LegacyDeathbanServer adapter = new LegacyDeathbanServer(mock(Plugin.class));

                assertTrue(adapter.isDeathbanFaction(player.asPlayer()));
                adapter.saveInventoryUponDeath(player.asPlayer());
                verify(restore).saveInventoryUponDeath(player.asPlayer());
                assertTrue(adapter.isEotwActive());
                assertFalse(adapter.fireDeathbanEvent(player.asPlayer()));
                assertEquals(1, server.events().size());
                assertTrue(server.events().get(0) instanceof PlayerDeathbanEvent);
                assertEquals(player.asPlayer(), ((PlayerDeathbanEvent) server.events().get(0)).getPlayer());

                adapter.kick(player.asPlayer(), "banned");
                assertEquals(2, server.events().size());
                assertTrue(server.events().get(1) instanceof LazarusKickEvent);
                verify(player.asPlayer()).kickPlayer("banned");
            } finally {
                lazarusField.set(null, oldLazarus);
                claimField.set(null, oldClaim);
            }
        }
    }

    @Test
    void cancelledDeathbanAndKickEventsAreRespected() throws Exception {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            doAnswer(invocation -> {
                Object event = invocation.getArgument(0);
                if(event instanceof PlayerDeathbanEvent) {
                    ((PlayerDeathbanEvent) event).setCancelled(true);
                }
                if(event instanceof LazarusKickEvent) {
                    ((LazarusKickEvent) event).setCancelled(true);
                }
                server.events().add(null);
                return null;
            }).when(server.pluginManager()).callEvent(any());

            LegacyDeathbanServer adapter = new LegacyDeathbanServer(mock(Plugin.class));
            TestDeathbanPlayer player = new TestDeathbanPlayer("Player");

            assertTrue(adapter.fireDeathbanEvent(player.asPlayer()));
            adapter.kick(player.asPlayer(), "banned");
            verify(player.asPlayer(), never()).kickPlayer(any(String.class));
        }
    }
}
