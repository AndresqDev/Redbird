package me.qiooip.lazarus.modules.combattag.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyCombatTagAttackers;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatTagClock;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatTagMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatTagSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatTagTimers;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.combattag.api.CombatTagMessage;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.CombatTagTimer;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyCombatTagAdaptersTest {

    @Test
    void settingsReadLiveConfig() {
        boolean oldEnd = Config.COMBAT_TAG_DISABLE_END_ENTRY;
        boolean oldChest = Config.COMBAT_TAG_DISABLE_ENDERCHESTS;
        boolean oldPlace = Config.COMBAT_TAG_PLACE_BLOCKS;
        boolean oldBreak = Config.COMBAT_TAG_BREAK_BLOCKS;
        List<String> oldCommands = Config.COMBAT_TAG_DISABLED_COMMANDS;
        try {
            Config.COMBAT_TAG_DISABLE_END_ENTRY = true;
            Config.COMBAT_TAG_DISABLE_ENDERCHESTS = true;
            Config.COMBAT_TAG_PLACE_BLOCKS = false;
            Config.COMBAT_TAG_BREAK_BLOCKS = false;
            Config.COMBAT_TAG_DISABLED_COMMANDS = Arrays.asList("/spawn");
            LegacyCombatTagSettings settings = new LegacyCombatTagSettings();
            assertTrue(settings.disableEndEntry());
            assertTrue(settings.disableEnderchests());
            assertFalse(settings.placeBlocks());
            assertFalse(settings.breakBlocks());
            assertEquals(Arrays.asList("/spawn"), settings.disabledCommands());
        } finally {
            Config.COMBAT_TAG_DISABLE_END_ENTRY = oldEnd;
            Config.COMBAT_TAG_DISABLE_ENDERCHESTS = oldChest;
            Config.COMBAT_TAG_PLACE_BLOCKS = oldPlace;
            Config.COMBAT_TAG_BREAK_BLOCKS = oldBreak;
            Config.COMBAT_TAG_DISABLED_COMMANDS = oldCommands;
        }
    }

    @Test
    void messagesReadLiveLanguage() {
        String oldPrefix = Language.PREFIX;
        String oldCommand = Language.COMBAT_TAG_COMMAND_DENY;
        try {
            Language.PREFIX = "LP";
            Language.COMBAT_TAG_COMMAND_DENY = "cmd";
            Language.COMBAT_TAG_BLOCK_BREAK_DENY = "brk";
            Language.COMBAT_TAG_BLOCK_PLACE_DENY = "plc";
            Language.COMBAT_TAG_END_PORTAL_TELEPORT_DENY = "end";
            Language.COMBAT_TAG_ENDERCHEST_DENY = "chest";
            LegacyCombatTagMessages messages = new LegacyCombatTagMessages();
            assertEquals("LP", messages.prefix());
            assertEquals("cmd", messages.message(CombatTagMessage.COMBAT_TAG_COMMAND_DENY));
            assertEquals("brk", messages.message(CombatTagMessage.COMBAT_TAG_BLOCK_BREAK_DENY));
            assertEquals("plc", messages.message(CombatTagMessage.COMBAT_TAG_BLOCK_PLACE_DENY));
            assertEquals("end", messages.message(CombatTagMessage.COMBAT_TAG_END_PORTAL_TELEPORT_DENY));
            assertEquals("chest", messages.message(CombatTagMessage.COMBAT_TAG_ENDERCHEST_DENY));
            Language.COMBAT_TAG_COMMAND_DENY = "changed";
            assertEquals("changed", messages.message(CombatTagMessage.COMBAT_TAG_COMMAND_DENY));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.COMBAT_TAG_COMMAND_DENY = oldCommand;
        }
    }

    @Test
    void timersDelegateToTimerManager() throws Exception {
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
            LegacyCombatTagTimers timers = new LegacyCombatTagTimers();
            assertTrue(timers.isActive(player));
            timers.activate(player);
            timers.cancel(player);
            assertFalse(timers.isActive(player));
            verify(timer, org.mockito.Mockito.times(2)).isActive(player);
            verify(timer).activate(player);
            verify(timer).cancel(player);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void attackersAndClockDelegate() {
        EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
        Player player = mock(Player.class);
        when(event.getDamager()).thenReturn(player);
        assertEquals(player, new LegacyCombatTagAttackers().getAttacker(event));

        long before = System.currentTimeMillis();
        long value = new LegacyCombatTagClock().currentTimeMillis();
        long after = System.currentTimeMillis();
        assertTrue(value >= before && value <= after);
    }
}
