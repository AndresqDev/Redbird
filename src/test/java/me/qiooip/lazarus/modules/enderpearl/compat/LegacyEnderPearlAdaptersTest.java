package me.qiooip.lazarus.modules.enderpearl.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyEnderPearlAbilities;
import me.qiooip.lazarus.compat.lazarus.LegacyEnderPearlMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyEnderPearlSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyEnderPearlTags;
import me.qiooip.lazarus.compat.lazarus.LegacyEnderPearlTimers;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlLaunch;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlProjectileTag;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlRefund;
import me.qiooip.lazarus.modules.pvp.api.PvpApi;
import me.qiooip.lazarus.testsupport.TestProjectile;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.EnderPearlTimer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyEnderPearlAdaptersTest {

    @Test
    void settingsReadLiveConfig() {
        boolean oldEnabled = Config.ENDER_PEARL_COOLDOWN_ENABLED;
        int oldTime = Config.ENDER_PEARL_COOLDOWN_TIME;
        boolean oldRefund = Config.ENDER_PEARL_REFUND_ENDER_PEARL_ON_CANCEL;
        try {
            Config.ENDER_PEARL_COOLDOWN_ENABLED = false;
            Config.ENDER_PEARL_COOLDOWN_TIME = 42;
            Config.ENDER_PEARL_REFUND_ENDER_PEARL_ON_CANCEL = false;
            LegacyEnderPearlSettings settings = new LegacyEnderPearlSettings();
            assertFalse(settings.cooldownEnabled());
            assertEquals(42, settings.cooldownTime());
            assertFalse(settings.refundOnCancel());
            Config.ENDER_PEARL_COOLDOWN_ENABLED = true;
            assertTrue(settings.cooldownEnabled());
        } finally {
            Config.ENDER_PEARL_COOLDOWN_ENABLED = oldEnabled;
            Config.ENDER_PEARL_COOLDOWN_TIME = oldTime;
            Config.ENDER_PEARL_REFUND_ENDER_PEARL_ON_CANCEL = oldRefund;
        }
    }

    @Test
    void timersDelegateToTimerManagerEnderPearlTimer() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            EnderPearlTimer timer = mock(EnderPearlTimer.class);
            Player player = mock(Player.class);
            when(manager.getEnderPearlTimer()).thenReturn(timer);
            when(timer.isActive(player)).thenReturn(true, false);
            when(timer.getTimeLeft(player)).thenReturn("7.5");
            field.set(null, manager);
            LegacyEnderPearlTimers timers = new LegacyEnderPearlTimers();

            assertTrue(timers.isActive(player));
            assertFalse(timers.isActive(player));
            assertEquals("7.5", timers.timeLeft(player));
            timers.activate(player, 12);
            timers.cancel(player);

            verify(timer, org.mockito.Mockito.times(2)).isActive(player);
            verify(timer).getTimeLeft(player);
            verify(timer).activate(player, 12);
            verify(timer).cancel(player);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void abilitiesPrepareLaunchDelegatesToPvpApi() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            PvpApi pvpApi = mock(PvpApi.class);
            Player player = mock(Player.class);
            ItemStack item = new ItemStack(Material.ENDER_PEARL);
            when(plugin.getPvpApi()).thenReturn(pvpApi);
            when(pvpApi.enderPearlCooldown(player, item, 15)).thenReturn(15, 4, 15, 15);
            when(pvpApi.enderPearlActivatesTimer(item)).thenReturn(true, true, true, false);
            field.set(null, plugin);
            LegacyEnderPearlAbilities adapter = new LegacyEnderPearlAbilities();

            EnderPearlLaunch normal = adapter.prepareLaunch(player, item, 15);
            assertEquals(15, normal.cooldown());
            assertTrue(normal.activateTimer());

            EnderPearlLaunch reduced = adapter.prepareLaunch(player, item, 15);
            assertEquals(4, reduced.cooldown());
            assertTrue(reduced.activateTimer());

            EnderPearlLaunch defaultFast = adapter.prepareLaunch(player, item, 15);
            assertEquals(15, defaultFast.cooldown());
            assertTrue(defaultFast.activateTimer());

            EnderPearlLaunch suppressed = adapter.prepareLaunch(player, item, 15);
            assertEquals(15, suppressed.cooldown());
            assertFalse(suppressed.activateTimer());
            verify(pvpApi, org.mockito.Mockito.times(4)).enderPearlCooldown(player, item, 15);
            verify(pvpApi, org.mockito.Mockito.times(4)).enderPearlActivatesTimer(item);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void abilitiesRefundDelegatesToPvpApiAndReturnsFallbackPearl() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(me.qiooip.lazarus.modules.enderpearl.support.TestBukkitServer server =
            me.qiooip.lazarus.modules.enderpearl.support.TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            PvpApi pvpApi = mock(PvpApi.class);
            ItemStack fakeItem = new ItemStack(Material.ENDER_PEARL, 2);
            ItemStack fastItem = new ItemStack(Material.ENDER_PEARL, 3);
            Player player = mock(Player.class);
            when(plugin.getPvpApi()).thenReturn(pvpApi);
            when(pvpApi.refundEnderPearlAbility(player, "FAKE_PEARL")).thenReturn(fakeItem);
            when(pvpApi.refundEnderPearlAbility(player, "FAST_PEARL")).thenReturn(fastItem);
            field.set(null, plugin);
            LegacyEnderPearlAbilities adapter = new LegacyEnderPearlAbilities();

            ItemStack normal = adapter.refundItem(player, EnderPearlRefund.NORMAL);
            assertEquals(Material.ENDER_PEARL, normal.getType());
            assertEquals(1, normal.getAmount());

            assertSame(fakeItem, adapter.refundItem(player, EnderPearlRefund.FAKE_PEARL));
            assertSame(fastItem, adapter.refundItem(player, EnderPearlRefund.FAST_PEARL));
            verify(pvpApi).refundEnderPearlAbility(player, "FAKE_PEARL");
            verify(pvpApi).refundEnderPearlAbility(player, "FAST_PEARL");
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void tagsDelegateRefundAndProjectileMetadataThroughLazarus() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            Player player = mock(Player.class);
            Projectile projectile = TestProjectile.create(org.bukkit.entity.EntityType.ARROW, player)
                .metadata("fakePearl").projectile();
            when(player.hasMetadata("enderpearlRefund")).thenReturn(true, false);
            field.set(null, plugin);
            LegacyEnderPearlTags tags = new LegacyEnderPearlTags();

            assertTrue(tags.hasRefundTag(player));
            assertFalse(tags.hasRefundTag(player));
            tags.removeRefundTag(player);
            verify(player).removeMetadata("enderpearlRefund", plugin);
            assertTrue(tags.projectileHasTag(projectile, EnderPearlProjectileTag.FAKE_PEARL));
            assertFalse(tags.projectileHasTag(projectile, EnderPearlProjectileTag.FAST_PEARL));
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void messagesReadLiveLanguageAndReplaceSeconds() {
        String oldPrefix = Language.PREFIX;
        String oldDeny = Language.ENDERPEARL_DENY_MESSAGE;
        try {
            Language.PREFIX = "LP";
            Language.ENDERPEARL_DENY_MESSAGE = "deny:<seconds>:<seconds>";
            LegacyEnderPearlMessages messages = new LegacyEnderPearlMessages();
            assertEquals("LP", messages.prefix());
            assertEquals("deny:7.5:7.5", messages.denyMessage("7.5"));
            Language.ENDERPEARL_DENY_MESSAGE = "changed";
            assertEquals("changed", messages.denyMessage("7.5"));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.ENDERPEARL_DENY_MESSAGE = oldDeny;
        }
    }
}
