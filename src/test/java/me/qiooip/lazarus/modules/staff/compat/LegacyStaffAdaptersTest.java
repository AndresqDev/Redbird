package me.qiooip.lazarus.modules.staff.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCapzones;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffClickableBlocks;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffTabRelations;
import me.qiooip.lazarus.games.conquest.ConquestManager;
import me.qiooip.lazarus.games.koth.KothManager;
import me.qiooip.lazarus.modules.staff.support.TestBukkitServer;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import me.qiooip.lazarus.staffmode.event.StaffModeToggleEvent;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyStaffAdaptersTest {

    @Test
    void eventsFireLegacyToggleEvent() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player player = mock(Player.class);

            new LegacyStaffEvents().toggleStaffMode(player, true);
            new LegacyStaffEvents().toggleStaffMode(player, false);

            assertEquals(2, server.events().size());
            Event first = server.events().get(0);
            assertTrue(first instanceof StaffModeToggleEvent);
            StaffModeToggleEvent enable = (StaffModeToggleEvent) first;
            assertSame(player, enable.getPlayer());
            assertTrue(enable.isEnable());
            StaffModeToggleEvent disable = (StaffModeToggleEvent) server.events().get(1);
            assertSame(player, disable.getPlayer());
            assertEquals(false, disable.isEnable());
        }
    }

    @Test
    void schedulerRunsTaskSynchronouslyWithPlugin() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Plugin plugin = mock(Plugin.class);
            Runnable runnable = mock(Runnable.class);

            new LegacyStaffScheduler(plugin).runSync(runnable);

            verify(server.scheduler()).runTask(plugin, runnable);
        }
    }

    @Test
    void capzonesToggleBothKothAndConquest() throws Exception {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        Lazarus plugin = mock(Lazarus.class);
        KothManager koth = mock(KothManager.class);
        ConquestManager conquest = mock(ConquestManager.class);
        when(plugin.getKothManager()).thenReturn(koth);
        when(plugin.getConquestManager()).thenReturn(conquest);
        Player player = mock(Player.class);

        try {
            instanceField.set(null, plugin);

            new LegacyStaffCapzones().togglePlayerCapzone(player, false);

            verify(koth).togglePlayerCapzone(player, false);
            verify(conquest).togglePlayerCapzone(player, false);
        } finally {
            instanceField.set(null, oldInstance);
        }
    }

    @Test
    void tabRelationsDelegatesToScoreboardManager() throws Exception {
        Field instanceField = ScoreboardManager.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        ScoreboardManager manager = mock(ScoreboardManager.class);
        Player player = mock(Player.class);

        try {
            instanceField.set(null, manager);

            new LegacyStaffTabRelations().updateTabRelations(player);

            verify(manager).updateTabRelations(player, false);
        } finally {
            instanceField.set(null, oldInstance);
        }
    }

    @Test
    void clickableBlocksDelegatesToNmsUtilsSingleton() throws Exception {
        Field instanceField = NmsUtils.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        NmsUtils nms = mock(NmsUtils.class);
        Set<Material> clickable = Collections.singleton(Material.CHEST);
        when(nms.getClickableItems()).thenReturn(clickable);

        try {
            instanceField.set(null, nms);

            Set<Material> result = new LegacyStaffClickableBlocks().clickableBlocks();

            assertSame(clickable, result);
            assertNotNull(result);
        } finally {
            instanceField.set(null, oldInstance);
        }
    }

    @Test
    void playersDelegateNameUuidAndMaxPlayers() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player player = mock(Player.class);
            LegacyStaffPlayers players = new LegacyStaffPlayers();
            java.util.UUID uuid = java.util.UUID.randomUUID();
            when(server.server().getPlayer("Name")).thenReturn(player);
            when(server.server().getPlayer(uuid)).thenReturn(player);

            assertSame(player, players.getPlayer("Name"));
            assertSame(player, players.getPlayer(uuid));
            assertEquals(20, players.maxPlayers());
        }
    }
}
