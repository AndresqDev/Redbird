package me.qiooip.lazarus.modules.staffcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsCustomTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsPlayerTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsSaleTimers;
import me.qiooip.lazarus.modules.staffcommands.api.StaffPlayerTimer;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.custom.CustomTimer;
import me.qiooip.lazarus.timer.scoreboard.AppleTimer;
import me.qiooip.lazarus.timer.scoreboard.CombatTagTimer;
import me.qiooip.lazarus.timer.scoreboard.EnderPearlTimer;
import me.qiooip.lazarus.timer.scoreboard.GAppleTimer;
import me.qiooip.lazarus.timer.scoreboard.KeySaleTimer;
import me.qiooip.lazarus.timer.scoreboard.PvpProtTimer;
import me.qiooip.lazarus.timer.scoreboard.SaleTimer;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyStaffCommandsTimerAdaptersTest {

    @Test
    void customTimersDelegateListCancelAndActivate() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            CustomTimer custom = mock(CustomTimer.class);
            CommandSender sender = mock(CommandSender.class);
            String[] args = new String[] { "start", "Alpha", "Placeholder", "30" };
            when(manager.getCustomTimer()).thenReturn(custom);
            when(custom.cancel(sender, "Alpha")).thenReturn(true, false);
            field.set(null, manager);
            LegacyStaffCommandsCustomTimers adapter = new LegacyStaffCommandsCustomTimers();

            adapter.listActiveTimers(sender);
            assertTrue(adapter.cancel(sender, "Alpha"));
            assertFalse(adapter.cancel(sender, "Alpha"));
            adapter.activate(sender, args, 30);

            verify(custom).listActiveTimers(sender);
            verify(custom, org.mockito.Mockito.times(2)).cancel(sender, "Alpha");
            verify(custom).activate(sender, args, 30);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void saleTimersSelectStoreOrKeyUsingLegacyRule() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            SaleTimer store = mock(SaleTimer.class);
            KeySaleTimer key = mock(KeySaleTimer.class);
            when(manager.getSaleTimer()).thenReturn(store);
            when(manager.getKeySaleTimer()).thenReturn(key);
            when(store.isActive()).thenReturn(true);
            when(store.getDynamicTimeLeft()).thenReturn("00:10");
            when(key.getDynamicTimeLeft()).thenReturn("00:20");
            field.set(null, manager);
            LegacyStaffCommandsSaleTimers adapter = new LegacyStaffCommandsSaleTimers();

            assertTrue(adapter.isActive("Store"));
            assertTrue(adapter.isActive("store"));
            assertTrue(adapter.isActive("STORE"));
            adapter.activate("Store", 60);
            assertEquals("00:10", adapter.timeLeft("Store"));
            adapter.cancel("Store");
            assertFalse(adapter.isActive("Key"));
            adapter.activate("Key", 30);
            assertEquals("00:20", adapter.timeLeft("Key"));
            adapter.cancel("Key");
            assertEquals("00:20", adapter.timeLeft("not-store"));

            verify(store, org.mockito.Mockito.times(3)).isActive();
            verify(store).activate(60);
            verify(store).getDynamicTimeLeft();
            verify(store).cancel();
            verify(key).isActive();
            verify(key).activate(30);
            verify(key, org.mockito.Mockito.times(2)).getDynamicTimeLeft();
            verify(key).cancel();
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void playerTimersResolveNamesAndWrapPvpProtLocationActivation() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            AppleTimer apple = mock(AppleTimer.class);
            CombatTagTimer combat = mock(CombatTagTimer.class);
            EnderPearlTimer pearl = mock(EnderPearlTimer.class);
            GAppleTimer gapple = mock(GAppleTimer.class);
            PvpProtTimer pvp = mock(PvpProtTimer.class);
            when(manager.getAppleTimer()).thenReturn(apple);
            when(manager.getCombatTagTimer()).thenReturn(combat);
            when(manager.getEnderPearlTimer()).thenReturn(pearl);
            when(manager.getGAppleTimer()).thenReturn(gapple);
            when(manager.getPvpProtTimer()).thenReturn(pvp);
            when(apple.isActive(org.mockito.ArgumentMatchers.any(Player.class))).thenReturn(true, false);
            field.set(null, manager);
            LegacyStaffCommandsPlayerTimers adapter = new LegacyStaffCommandsPlayerTimers();
            Player player = mock(Player.class);
            Location location = mock(Location.class);

            StaffPlayerTimer appleTimer = adapter.byName("apple");
            assertFalse(appleTimer.isPvpProt());
            assertTrue(appleTimer.isActive(player));
            assertFalse(appleTimer.isActive(player));
            appleTimer.activate(player, 10);
            appleTimer.cancel(player);
            verify(apple, org.mockito.Mockito.times(2)).isActive(player);
            verify(apple).activate(player, 10);
            verify(apple).cancel(player);

            StaffPlayerTimer combatTimer = adapter.byName("COMBAT");
            combatTimer.activate(player, 11);
            verify(combat).activate(player, 11);

            StaffPlayerTimer pearlTimer = adapter.byName("enderpearl");
            pearlTimer.cancel(player);
            verify(pearl).cancel(player);

            StaffPlayerTimer gappleTimer = adapter.byName("GAPPLE");
            gappleTimer.cancel(player);
            verify(gapple).cancel(player);

            StaffPlayerTimer pvpTimer = adapter.byName("pvpprot");
            assertTrue(pvpTimer.isPvpProt());
            pvpTimer.activatePvpProt(player, 45, location);
            verify(pvp).activate(player, 45, location);
            assertSame(pvp, manager.getPvpProtTimer());
            assertNull(adapter.byName("unknown"));
        } finally {
            field.set(null, old);
        }
    }
}
