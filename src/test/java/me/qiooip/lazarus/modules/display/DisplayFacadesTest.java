package me.qiooip.lazarus.modules.display;

import me.qiooip.lazarus.modules.display.support.FakeDisplayClaims;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFactions;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFormatting;
import me.qiooip.lazarus.modules.display.support.FakeDisplayGames;
import me.qiooip.lazarus.modules.display.support.FakeDisplayLunar;
import me.qiooip.lazarus.modules.display.support.FakeDisplayNms;
import me.qiooip.lazarus.modules.display.support.FakeDisplayProfiles;
import me.qiooip.lazarus.modules.display.support.FakeDisplayScheduler;
import me.qiooip.lazarus.modules.display.support.FakeDisplayServer;
import me.qiooip.lazarus.modules.display.support.FakeDisplayStaff;
import me.qiooip.lazarus.modules.display.support.FakePlayerScoreboard;
import me.qiooip.lazarus.modules.display.support.FakePlayerTab;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardAbilities;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardMessages;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardPvpClass;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardSettings;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardSotw;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardTimers;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardUpdater;
import me.qiooip.lazarus.modules.display.support.FakeTabConfig;
import me.qiooip.lazarus.modules.display.support.FakeTabUpdater;
import me.qiooip.lazarus.modules.display.support.RecordingDisplayListeners;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import me.qiooip.lazarus.tab.TabManager;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DisplayFacadesTest {

    private FakeTabConfig tabConfig() {
        FakeTabConfig config = new FakeTabConfig();
        config.sectionData("FACTION_INFO_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 4)
            .putList("NO_FACTION", Arrays.asList("no1", "no2"))
            .putList("IN_FACTION", Arrays.asList("dtr", "home"));
        config.sectionData("NEXT_KOTH_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 52)
            .putList("NONE_SCHEDULED", Collections.singletonList("none"))
            .putList("SCHEDULED", Collections.emptyList())
            .putList("RUNNING_KOTH", Collections.emptyList());
        config.sectionData("PLAYER_LIST_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 25)
            .putInt("NUMBER_OF_PLAYERS", 2)
            .putString("FACTION_NAME_COLOR", "§5")
            .putString("PLAYER_COLOR", "§a");
        return config;
    }

    @Test
    void scoreboardFacadeDelegatesToModuleServiceAndDisables() {
        FakeDisplayNms nms = new FakeDisplayNms();
        FakeDisplayScheduler scheduler = new FakeDisplayScheduler();
        FakeDisplayServer server = new FakeDisplayServer();
        FakeScoreboardUpdater replacement = new FakeScoreboardUpdater();
        RecordingDisplayListeners listeners = new RecordingDisplayListeners();
        ScoreboardModule module = new ScoreboardModule(
            new FakeScoreboardSettings(), new FakeScoreboardMessages(), server, scheduler, nms,
            new FakeDisplayFormatting(), new FakeDisplayFactions(), new FakeDisplayClaims(),
            new FakeDisplayStaff(), new FakeDisplayProfiles(), new FakeScoreboardTimers(),
            new FakeScoreboardAbilities(), new FakeScoreboardPvpClass(), new FakeScoreboardSotw(),
            new FakeDisplayGames(), new FakeDisplayLunar(), listeners);
        ScoreboardManager facade = ScoreboardManager.attach(module);
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn("Alice");
        FakePlayerScoreboard scoreboard = new FakePlayerScoreboard();
        nms.scoreboard = scoreboard;

        assertSame(facade, ScoreboardManager.getInstance());
        facade.loadScoreboard(player);
        assertSame(scoreboard, facade.getPlayerScoreboard(player));
        assertSame(module.service().getScoreboards(), facade.getScoreboards());
        assertSame(module.service().getStaffSb(), facade.getStaffSb());

        facade.setUpdater(replacement);
        assertSame(replacement, facade.getUpdater());

        facade.updateTabRelations(player, true);
        assertTrue(scheduler.asyncTasks.size() >= 1);
        facade.toggleStaffScoreboard(player);
        assertTrue(facade.getStaffSb().contains(player.getUniqueId()));
        facade.disable();
        assertTrue(replacement.cancelled);
        assertTrue(scoreboard.unregistered);
        assertNull(facade.getPlayerScoreboard(player));
    }

    @Test
    void tabFacadeDelegatesToModuleServiceAndDisables() {
        FakeTabConfig config = this.tabConfig();
        FakeDisplayNms nms = new FakeDisplayNms();
        FakeDisplayScheduler scheduler = new FakeDisplayScheduler();
        FakeDisplayServer server = new FakeDisplayServer();
        FakeTabUpdater replacement = new FakeTabUpdater();
        RecordingDisplayListeners listeners = new RecordingDisplayListeners();
        TabModule module = new TabModule(config, server, scheduler, nms,
            new FakeDisplayFormatting(), new FakeDisplayFactions(), new FakeDisplayClaims(),
            new FakeDisplayStaff(), new FakeDisplayProfiles(), new FakeDisplayGames(), listeners);
        TabManager facade = TabManager.attach(module);
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn("Alice");
        FakePlayerTab tab = new FakePlayerTab(player);
        nms.tab = tab;

        assertSame(facade, TabManager.getInstance());
        facade.loadTab(player);
        assertSame(tab, facade.getTab(player));
        facade.setUpdater(replacement);
        assertSame(replacement, facade.getUpdater());
        facade.registerTabModule(new me.qiooip.lazarus.tab.module.TabModule(true, 1) {
            @Override
            public void apply(me.qiooip.lazarus.tab.PlayerTab playerTab) {
            }
        });
        assertEquals(1, replacement.modules.size());
        facade.removeTab(player);
        assertTrue(tab.unregistered);
        assertNull(facade.getTab(player));

        FakePlayerTab second = new FakePlayerTab(player);
        nms.tab = second;
        facade.loadTab(player);
        server.online.add(player);
        facade.disable();
        assertTrue(replacement.cancelled);
        assertTrue(second.unregistered);
        assertNull(facade.getTab(player));
    }
}
