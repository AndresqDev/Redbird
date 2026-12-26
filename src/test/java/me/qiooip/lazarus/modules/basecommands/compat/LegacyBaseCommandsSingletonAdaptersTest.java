package me.qiooip.lazarus.modules.basecommands.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsCombatLoggers;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsNms;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsVitals;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsProfile;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerApi;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.CombatTagTimer;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyBaseCommandsSingletonAdaptersTest {

    @Test
    void profilesAdapterLooksUpUserdataOnceAndDelegatesProfileOperations() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ProfilesApi profiles = mock(ProfilesApi.class);
            Player player = mock(Player.class);
            Player target = mock(Player.class);
            Userdata data = mock(Userdata.class);
            Location location = mock(Location.class);
            when(lazarus.getUserdataManager()).thenReturn(profiles);
            when(profiles.getUserdata(player)).thenReturn(data);
            when(data.getLastLocation()).thenReturn(location);
            when(data.isIgnoring(target)).thenReturn(true, false);
            field.set(null, lazarus);
            LegacyBaseCommandsProfiles adapter = new LegacyBaseCommandsProfiles();

            BaseCommandsProfile profile = adapter.profile(player);
            assertSame(location, profile.lastLocation());
            assertSame(location, profile.lastLocation());
            assertTrue(profile.isIgnoring(target));
            assertFalse(profile.isIgnoring(target));
            profile.addIgnoring(target);
            profile.removeIgnoring(target);

            verify(profiles, times(1)).getUserdata(player);
            verify(data, times(2)).getLastLocation();
            verify(data, times(2)).isIgnoring(target);
            verify(data).addIgnoring(target);
            verify(data).removeIgnoring(target);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void timersAdapterDelegatesToCombatTagTimer() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            CombatTagTimer timer = mock(CombatTagTimer.class);
            Player player = mock(Player.class);
            when(manager.getCombatTagTimer()).thenReturn(timer);
            when(timer.isActive(player)).thenReturn(true, false);
            field.set(null, manager);
            LegacyBaseCommandsTimers timers = new LegacyBaseCommandsTimers();

            assertTrue(timers.isCombatTagged(player));
            assertFalse(timers.isCombatTagged(player));
            verify(manager, times(2)).getCombatTagTimer();
            verify(timer, times(2)).isActive(player);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void nmsAdapterDelegatesToNmsSingleton() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            NmsUtils nms = mock(NmsUtils.class);
            Player player = mock(Player.class);
            when(nms.isSpigot18()).thenReturn(true, false);
            when(nms.isInvulnerable(player)).thenReturn(true, false);
            when(nms.getPing(player)).thenReturn(37);
            field.set(null, nms);
            LegacyBaseCommandsNms adapter = new LegacyBaseCommandsNms();

            assertTrue(adapter.isSpigot18());
            assertFalse(adapter.isSpigot18());
            adapter.toggleInvulnerable(player);
            assertTrue(adapter.isInvulnerable(player));
            assertFalse(adapter.isInvulnerable(player));
            assertEquals(37, adapter.getPing(player));
            verify(nms, times(2)).isSpigot18();
            verify(nms).toggleInvulnerable(player);
            verify(nms, times(2)).isInvulnerable(player);
            verify(nms).getPing(player);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void combatLoggersAdapterDelegatesToCombatLoggerApi() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            CombatLoggerApi api = mock(CombatLoggerApi.class);
            when(lazarus.getCombatLoggerHandler()).thenReturn(api);
            field.set(null, lazarus);
            LegacyBaseCommandsCombatLoggers adapter = new LegacyBaseCommandsCombatLoggers();

            adapter.setKickAll(true);
            adapter.setKickAll(false);
            verify(api).setKickAll(true);
            verify(api).setKickAll(false);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void vitalsAdapterDelegatesToHealthFunctions() {
        java.util.List<Double> healthValues = new java.util.ArrayList<>();
        LegacyBaseCommandsVitals vitals = new LegacyBaseCommandsVitals(
            player -> 30.0D, (player, health) -> healthValues.add(health));

        assertEquals(30.0D, vitals.maxHealth(null));
        vitals.setHealth(null, 12.5D);
        assertEquals(java.util.Collections.singletonList(12.5D), healthValues);
    }
}
