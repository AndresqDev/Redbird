package me.qiooip.lazarus.modules.minecartelevator.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMinecartElevatorClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyMinecartElevatorMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyMinecartElevatorScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyMinecartElevatorSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyMinecartElevatorTimers;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.CombatTagTimer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyMinecartElevatorAdaptersTest {

    @Test
    void settingsReadLiveConfig() {
        boolean oldEnabled = Config.MINECART_ELEVATOR_ENABLED;
        boolean oldCombat = Config.MINECART_ELEVATOR_DISABLED_IN_COMBAT;
        boolean oldOwn = Config.MINECART_ELEVATOR_OWN_CLAIM_ONLY;
        try {
            Config.MINECART_ELEVATOR_ENABLED = false;
            Config.MINECART_ELEVATOR_DISABLED_IN_COMBAT = false;
            Config.MINECART_ELEVATOR_OWN_CLAIM_ONLY = true;
            LegacyMinecartElevatorSettings settings = new LegacyMinecartElevatorSettings();
            assertFalse(settings.enabled());
            assertFalse(settings.disabledInCombat());
            assertTrue(settings.ownClaimOnly());
            Config.MINECART_ELEVATOR_ENABLED = true;
            assertTrue(settings.enabled());
        } finally {
            Config.MINECART_ELEVATOR_ENABLED = oldEnabled;
            Config.MINECART_ELEVATOR_DISABLED_IN_COMBAT = oldCombat;
            Config.MINECART_ELEVATOR_OWN_CLAIM_ONLY = oldOwn;
        }
    }

    @Test
    void messagesReadLiveLanguage() {
        String oldPrefix = Language.PREFIX;
        String oldOwn = Language.MINECART_ELEVATOR_OWN_CLAIM_ONLY;
        String oldCombat = Language.MINECART_ELEVATOR_DENY_COMBAT;
        String oldNoLoc = Language.MINECART_ELEVATOR_NO_VALID_LOCATION;
        try {
            Language.PREFIX = "LP";
            Language.MINECART_ELEVATOR_OWN_CLAIM_ONLY = "own";
            Language.MINECART_ELEVATOR_DENY_COMBAT = "combat";
            Language.MINECART_ELEVATOR_NO_VALID_LOCATION = "noloc";
            LegacyMinecartElevatorMessages messages = new LegacyMinecartElevatorMessages();
            assertEquals("LPown", messages.ownClaimOnlyMessage());
            assertEquals("LPcombat", messages.denyCombatMessage());
            assertEquals("LPnoloc", messages.noValidLocationMessage());
            Language.MINECART_ELEVATOR_DENY_COMBAT = "changed";
            assertEquals("LPchanged", messages.denyCombatMessage());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.MINECART_ELEVATOR_OWN_CLAIM_ONLY = oldOwn;
            Language.MINECART_ELEVATOR_DENY_COMBAT = oldCombat;
            Language.MINECART_ELEVATOR_NO_VALID_LOCATION = oldNoLoc;
        }
    }

    @Test
    void claimsCompareIdentityBetweenPlayerFactionAndClaimFaction() throws Exception {
        Field factionsField = FactionsManager.class.getDeclaredField("instance");
        factionsField.setAccessible(true);
        Field claimsField = ClaimManager.class.getDeclaredField("instance");
        claimsField.setAccessible(true);
        Object oldFactions = factionsField.get(null);
        Object oldClaims = claimsField.get(null);
        try {
            FactionsManager factions = mock(FactionsManager.class);
            ClaimManager claims = mock(ClaimManager.class);
            Player player = mock(Player.class);
            Location location = mock(Location.class);
            PlayerFaction faction = mock(PlayerFaction.class);
            Faction other = mock(Faction.class);
            factionsField.set(null, factions);
            claimsField.set(null, claims);
            when(factions.getPlayerFaction(player)).thenReturn(faction);
            when(claims.getFactionAt(location)).thenReturn(faction, other);
            LegacyMinecartElevatorClaims adapter = new LegacyMinecartElevatorClaims();

            assertTrue(adapter.isOwnClaim(player, location));
            assertFalse(adapter.isOwnClaim(player, location));
            assertEquals(faction, factions.getPlayerFaction(player));
        } finally {
            factionsField.set(null, oldFactions);
            claimsField.set(null, oldClaims);
        }
    }

    @Test
    void timersDelegateToCombatTagTimer() throws Exception {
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
            LegacyMinecartElevatorTimers timers = new LegacyMinecartElevatorTimers();
            assertTrue(timers.isCombatTagged(player));
            assertFalse(timers.isCombatTagged(player));
            verify(timer, org.mockito.Mockito.times(2)).isActive(player);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void schedulerRunsThroughTasks() throws Exception {
        Field field = me.qiooip.lazarus.Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(me.qiooip.lazarus.modules.minecartelevator.support.TestBukkitServer ignored =
                me.qiooip.lazarus.modules.minecartelevator.support.TestBukkitServer.install()) {
            me.qiooip.lazarus.Lazarus plugin = mock(me.qiooip.lazarus.Lazarus.class);
            field.set(null, plugin);
            boolean[] ran = { false };
            new LegacyMinecartElevatorScheduler().runSync(() -> ran[0] = true);
            org.mockito.ArgumentCaptor<Runnable> captor =
                org.mockito.ArgumentCaptor.forClass(Runnable.class);
            verify(((org.bukkit.Server) org.bukkit.Bukkit.getServer()).getScheduler())
                .runTask(org.mockito.ArgumentMatchers.eq(plugin), captor.capture());
            captor.getValue().run();
            assertTrue(ran[0]);
        } finally {
            field.set(null, old);
        }
    }
}
