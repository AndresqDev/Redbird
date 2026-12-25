package me.qiooip.lazarus.modules.combatlogger.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatLoggerEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatLoggerMetadata;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatLoggerProtections;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatLoggers;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.handlers.event.CombatLoggerSpawnEvent;
import me.qiooip.lazarus.handlers.logger.CombatLogger;
import me.qiooip.lazarus.handlers.logger.CombatLoggerType;
import me.qiooip.lazarus.handlers.timer.SotwHandler;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerHandle;
import me.qiooip.lazarus.modules.combatlogger.support.TestBukkitServer;
import me.qiooip.lazarus.modules.staff.api.StaffModeApi;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.PvpProtTimer;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyCombatLoggerAdaptersTest {

    @Test
    void loggersRegisterConfiguredTypeAndWrapSpawnedCombatLogger() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        CombatLoggerType oldType = Config.COMBAT_LOGGER_TYPE;
        try {
            NmsUtils nms = mock(NmsUtils.class);
            World world = mock(World.class);
            Player player = mock(Player.class);
            CombatLogger legacy = mock(CombatLogger.class);
            Location location = mock(Location.class);
            when(legacy.getCombatLoggerHealth()).thenReturn(7.5F);
            when(legacy.getCombatLoggerLocation()).thenReturn(location);
            when(nms.spawnCombatLogger(world, player, CombatLoggerType.VILLAGER))
                .thenReturn(legacy);
            field.set(null, nms);
            Config.COMBAT_LOGGER_TYPE = CombatLoggerType.VILLAGER;
            LegacyCombatLoggers loggers = new LegacyCombatLoggers();

            loggers.registerType();
            verify(nms).registerCombatLogger(CombatLoggerType.VILLAGER);

            CombatLoggerHandle handle = loggers.spawn(world, player);
            assertNotNull(handle);
            verify(nms).spawnCombatLogger(world, player, CombatLoggerType.VILLAGER);
            assertEquals(7.5F, handle.getCombatLoggerHealth());
            assertSame(location, handle.getCombatLoggerLocation());
            handle.handleEffectChanges(player);
            verify(legacy).handleEffectChanges(player);
            handle.removeCombatLogger();
            verify(legacy).removeCombatLogger();

            when(nms.spawnCombatLogger(world, player, CombatLoggerType.VILLAGER))
                .thenReturn(null);
            assertNull(loggers.spawn(world, player));
        } finally {
            Config.COMBAT_LOGGER_TYPE = oldType;
            field.set(null, old);
        }
    }

    @Test
    void eventsFireCancellableCombatLoggerSpawnEventForPlayer() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player player = mock(Player.class);
            LegacyCombatLoggerEvents events = new LegacyCombatLoggerEvents();

            assertFalse(events.isSpawnCancelled(player));
            assertEquals(1, server.events().size());
            assertTrue(server.events().get(0) instanceof CombatLoggerSpawnEvent);
            assertSame(player, ((CombatLoggerSpawnEvent) server.events().get(0)).getPlayer());

            doAnswer(invocation -> {
                CombatLoggerSpawnEvent event = invocation.getArgument(0);
                event.setCancelled(true);
                server.events().add(event);
                return null;
            }).when(server.pluginManager()).callEvent(any(CombatLoggerSpawnEvent.class));

            assertTrue(events.isSpawnCancelled(player));
            assertEquals(2, server.events().size());
            assertTrue(((CombatLoggerSpawnEvent) server.events().get(1)).isCancelled());
        }
    }

    @Test
    void protectionsDelegateToTimerSotwStaffAndClaims() throws Exception {
        Field lazarusField = Lazarus.class.getDeclaredField("instance");
        lazarusField.setAccessible(true);
        Object oldLazarus = lazarusField.get(null);
        Field timerField = TimerManager.class.getDeclaredField("instance");
        timerField.setAccessible(true);
        Object oldTimer = timerField.get(null);
        Field claimField = ClaimManager.class.getDeclaredField("instance");
        claimField.setAccessible(true);
        Object oldClaim = claimField.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            TimerManager timers = mock(TimerManager.class);
            PvpProtTimer pvp = mock(PvpProtTimer.class);
            ClaimManager claims = mock(ClaimManager.class);
            Faction faction = mock(Faction.class);
            SotwHandler sotw = mock(SotwHandler.class);
            StaffModeApi staff = mock(StaffModeApi.class);
            Player player = mock(Player.class);
            when(plugin.getSotwHandler()).thenReturn(sotw);
            when(plugin.getStaffModeManager()).thenReturn(staff);
            when(timers.getPvpProtTimer()).thenReturn(pvp);
            when(pvp.isActive(player)).thenReturn(true, false);
            when(sotw.isUnderSotwProtection(player)).thenReturn(true, false);
            when(staff.isInStaffModeOrVanished(player)).thenReturn(true, false);
            when(claims.getFactionAt(player)).thenReturn(faction);
            when(faction.isSafezone()).thenReturn(true, false);
            lazarusField.set(null, plugin);
            timerField.set(null, timers);
            claimField.set(null, claims);
            LegacyCombatLoggerProtections protections = new LegacyCombatLoggerProtections();

            assertTrue(protections.isPvpProtectionActive(player));
            assertFalse(protections.isPvpProtectionActive(player));
            assertTrue(protections.isUnderSotwProtection(player));
            assertFalse(protections.isUnderSotwProtection(player));
            assertTrue(protections.isInStaffModeOrVanished(player));
            assertFalse(protections.isInStaffModeOrVanished(player));
            assertTrue(protections.isSafezone(player));
            assertFalse(protections.isSafezone(player));

            verify(pvp, org.mockito.Mockito.times(2)).isActive(player);
            verify(sotw, org.mockito.Mockito.times(2)).isUnderSotwProtection(player);
            verify(staff, org.mockito.Mockito.times(2)).isInStaffModeOrVanished(player);
            verify(claims, org.mockito.Mockito.times(2)).getFactionAt(player);
            verify(faction, org.mockito.Mockito.times(2)).isSafezone();
        } finally {
            lazarusField.set(null, oldLazarus);
            timerField.set(null, oldTimer);
            claimField.set(null, oldClaim);
        }
    }

    @Test
    void metadataDelegatesLogoutTagsToPluginInstance() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            Player player = mock(Player.class);
            when(player.hasMetadata("logout")).thenReturn(true, false);
            field.set(null, plugin);
            LegacyCombatLoggerMetadata metadata = new LegacyCombatLoggerMetadata();

            metadata.removeLoginLogoutMetadata(player);
            assertTrue(metadata.hasLogoutMetadata(player));
            assertFalse(metadata.hasLogoutMetadata(player));
            metadata.removeLogoutMetadata(player);

            verify(player).removeMetadata("Logout", plugin);
            verify(player, org.mockito.Mockito.times(2)).hasMetadata("logout");
            verify(player).removeMetadata("logout", plugin);
            verify(player, never()).removeMetadata("Logout", null);
        } finally {
            field.set(null, old);
        }
    }
}
