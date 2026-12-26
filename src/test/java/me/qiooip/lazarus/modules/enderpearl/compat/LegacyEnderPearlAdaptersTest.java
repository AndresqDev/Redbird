package me.qiooip.lazarus.modules.enderpearl.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.abilities.AbilitiesManager;
import me.qiooip.lazarus.abilities.AbilityItem;
import me.qiooip.lazarus.abilities.AbilityType;
import me.qiooip.lazarus.abilities.type.FakePearlAbility;
import me.qiooip.lazarus.abilities.type.FastPearlAbility;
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
import me.qiooip.lazarus.testsupport.TestProjectile;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.abilities.AbilitiesTimer;
import me.qiooip.lazarus.timer.abilities.GlobalAbilitiesTimer;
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
    void abilitiesPrepareLaunchHandlesDefaultFastPearlAndFakePearl() throws Exception {
        Field abilitiesField = AbilitiesManager.class.getDeclaredField("instance");
        abilitiesField.setAccessible(true);
        Object oldAbilities = abilitiesField.get(null);
        try {
            AbilitiesManager manager = mock(AbilitiesManager.class);
            Player player = mock(Player.class);
            ItemStack item = new ItemStack(Material.ENDER_PEARL);
            FastPearlAbility fast = mock(FastPearlAbility.class);
            FakePearlAbility fake = mock(FakePearlAbility.class);
            abilitiesField.set(null, manager);
            LegacyEnderPearlAbilities adapter = new LegacyEnderPearlAbilities();

            when(manager.getAbilityItem(item)).thenReturn(null);
            EnderPearlLaunch normal = adapter.prepareLaunch(player, item, 15);
            assertEquals(15, normal.cooldown());
            assertTrue(normal.activateTimer());

            when(manager.getAbilityItem(item)).thenReturn(fast);
            when(fast.hasFastPearlMetadata(player)).thenReturn(true);
            when(fast.getReducedDuration()).thenReturn(4);
            EnderPearlLaunch reduced = adapter.prepareLaunch(player, item, 15);
            assertEquals(4, reduced.cooldown());
            assertTrue(reduced.activateTimer());
            verify(fast).removeFastPearlMetadata(player);

            when(manager.getAbilityItem(item)).thenReturn(fast);
            when(fast.hasFastPearlMetadata(player)).thenReturn(false);
            EnderPearlLaunch defaultFast = adapter.prepareLaunch(player, item, 15);
            assertEquals(15, defaultFast.cooldown());
            assertTrue(defaultFast.activateTimer());

            when(manager.getAbilityItem(item)).thenReturn(fake);
            when(fake.isActivateEnderpearlTimer()).thenReturn(false, true);
            EnderPearlLaunch suppressed = adapter.prepareLaunch(player, item, 15);
            assertFalse(suppressed.activateTimer());
            EnderPearlLaunch activated = adapter.prepareLaunch(player, item, 15);
            assertTrue(activated.activateTimer());
        } finally {
            abilitiesField.set(null, oldAbilities);
        }
    }

    @Test
    void abilitiesRefundItemsCancelAbilityTimersAndReturnItems() throws Exception {
        Field abilitiesField = AbilitiesManager.class.getDeclaredField("instance");
        abilitiesField.setAccessible(true);
        Object oldAbilities = abilitiesField.get(null);
        Field timerField = TimerManager.class.getDeclaredField("instance");
        timerField.setAccessible(true);
        Object oldTimer = timerField.get(null);
        try(me.qiooip.lazarus.modules.enderpearl.support.TestBukkitServer server =
            me.qiooip.lazarus.modules.enderpearl.support.TestBukkitServer.install()) {
            AbilitiesManager manager = mock(AbilitiesManager.class);
            TimerManager timers = mock(TimerManager.class);
            GlobalAbilitiesTimer global = mock(GlobalAbilitiesTimer.class);
            AbilitiesTimer abilityTimer = mock(AbilitiesTimer.class);
            AbilityItem fake = mock(AbilityItem.class);
            AbilityItem fast = mock(AbilityItem.class);
            ItemStack fakeItem = new ItemStack(Material.ENDER_PEARL, 2);
            ItemStack fastItem = new ItemStack(Material.ENDER_PEARL, 3);
            Player player = mock(Player.class);
            when(timers.getGlobalAbilitiesTimer()).thenReturn(global);
            when(timers.getAbilitiesTimer()).thenReturn(abilityTimer);
            when(manager.getAbilityItemByType(AbilityType.FAKE_PEARL)).thenReturn(fake);
            when(manager.getAbilityItemByType(AbilityType.FAST_PEARL)).thenReturn(fast);
            when(fake.getItem()).thenReturn(fakeItem);
            when(fast.getItem()).thenReturn(fastItem);
            abilitiesField.set(null, manager);
            timerField.set(null, timers);
            LegacyEnderPearlAbilities adapter = new LegacyEnderPearlAbilities();

            ItemStack normal = adapter.refundItem(player, EnderPearlRefund.NORMAL);
            assertEquals(Material.ENDER_PEARL, normal.getType());
            assertEquals(1, normal.getAmount());

            assertSame(fakeItem, adapter.refundItem(player, EnderPearlRefund.FAKE_PEARL));
            verify(global, org.mockito.Mockito.times(1)).cancel(player);
            verify(abilityTimer).cancel(player, AbilityType.FAKE_PEARL);

            assertSame(fastItem, adapter.refundItem(player, EnderPearlRefund.FAST_PEARL));
            verify(global, org.mockito.Mockito.times(2)).cancel(player);
            verify(abilityTimer).cancel(player, AbilityType.FAST_PEARL);
        } finally {
            abilitiesField.set(null, oldAbilities);
            timerField.set(null, oldTimer);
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
