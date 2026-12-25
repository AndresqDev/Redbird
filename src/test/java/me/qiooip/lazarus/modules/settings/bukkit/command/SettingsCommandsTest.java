package me.qiooip.lazarus.modules.settings.bukkit.command;

import me.qiooip.lazarus.modules.settings.api.SettingsApi;
import me.qiooip.lazarus.modules.settings.api.SettingsMessage;
import me.qiooip.lazarus.modules.settings.support.FakeSettingsMessages;
import me.qiooip.lazarus.modules.settings.support.TestConsoleSender;
import me.qiooip.lazarus.modules.settings.support.TestSettingsPlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SettingsCommandsTest {

    private SettingsApi api;
    private FakeSettingsMessages messages;
    private SettingsCommandHandler settings;
    private TestSettingsPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(SettingsApi.class);
        this.messages = new FakeSettingsMessages();
        this.settings = new SettingsCommandHandler(this.api, this.messages);
        this.player = new TestSettingsPlayer("Player");
    }

    @Test
    void settingsConsolePermissionCastAndOpenInventory() {
        TestConsoleSender console = new TestConsoleSender();
        this.settings.execute(console, "settings", new String[0]);
        assertEquals(Collections.singletonList("P" + SettingsMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());

        this.settings.execute(this.player.asPlayer(), "settings", new String[0]);
        assertEquals(Collections.singletonList("P" + SettingsMessage.COMMANDS_NO_PERMISSION),
            this.player.messages());
        this.player.clearMessages();

        CommandSender remote = mock(CommandSender.class);
        when(remote.hasPermission("lazarus.settings")).thenReturn(true);
        assertThrows(ClassCastException.class,
            () -> this.settings.execute(remote, "settings", new String[0]));

        TestSettingsPlayer granted = new TestSettingsPlayer("Granted").permission("lazarus.settings");
        Inventory inventory = mock(Inventory.class);
        when(this.api.getSettingsInventory(granted.asPlayer())).thenReturn(inventory);
        this.settings.execute(granted.asPlayer(), "settings", new String[]{"ignored"});
        assertEquals(1, granted.opened().size());
        assertSame(inventory, granted.opened().get(0));
        assertTrue(granted.messages().isEmpty());
    }

    @Test
    void settingsTabCompletionChecksPermissionAndArguments() {
        TestConsoleSender denied = new TestConsoleSender();
        assertTrue(this.settings.tabComplete(denied, "settings", new String[]{""}).isEmpty());
        TestConsoleSender allowed = new TestConsoleSender("lazarus.settings");
        assertTrue(this.settings.tabComplete(allowed, "settings", new String[0]).isEmpty());
    }

    @Test
    void toggleConsoleRejectedBeforePermission() {
        ToggleSettingsCommandHandler toggle = new ToggleSettingsCommandHandler(this.api, this.messages,
            SettingsToggleOption.COBBLE, "lazarus.cobble");
        TestConsoleSender console = new TestConsoleSender();

        toggle.execute(console, "togglecobble", new String[0]);

        assertEquals(Collections.singletonList("P" + SettingsMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void toggleCobbleChecksPermissionAndCasts() {
        ToggleSettingsCommandHandler toggle = new ToggleSettingsCommandHandler(this.api, this.messages,
            SettingsToggleOption.COBBLE, "lazarus.cobble");
        this.toggleDenied(toggle, this.player);
        TestSettingsPlayer granted = new TestSettingsPlayer("Granted").permission("lazarus.cobble");
        toggle.execute(granted.asPlayer(), "cobble", new String[]{"ignored"});
        verify(this.api).toggleCobble(granted.asPlayer());
        assertTrue(toggle.tabComplete(this.player.asPlayer(), "togglecobble", new String[]{""}).isEmpty());
        assertTrue(toggle.tabComplete(granted.asPlayer(), "togglecobble", new String[0]).isEmpty());
        CommandSender remote = mock(CommandSender.class);
        when(remote.hasPermission("lazarus.cobble")).thenReturn(true);
        assertThrows(ClassCastException.class,
            () -> toggle.execute(remote, "togglecobble", new String[0]));
    }

    private void toggleDenied(ToggleSettingsCommandHandler toggle, TestSettingsPlayer denied) {
        toggle.execute(denied.asPlayer(), "togglecobble", new String[0]);
        assertEquals(Collections.singletonList("P" + SettingsMessage.COMMANDS_NO_PERMISSION),
            denied.messages());
        denied.clearMessages();
    }

    @Test
    void eachToggleOptionDelegatesToItsApiMethod() {
        TestSettingsPlayer p1 = new TestSettingsPlayer("P1");
        new ToggleSettingsCommandHandler(this.api, this.messages, SettingsToggleOption.PUBLIC_CHAT, null)
            .execute(p1.asPlayer(), "togglechat", new String[0]);
        verify(this.api).togglePublicChat(p1.asPlayer());

        TestSettingsPlayer p2 = new TestSettingsPlayer("P2");
        new ToggleSettingsCommandHandler(this.api, this.messages, SettingsToggleOption.COBBLE, null)
            .execute(p2.asPlayer(), "togglecobble", new String[0]);
        verify(this.api).toggleCobble(p2.asPlayer());

        TestSettingsPlayer p3 = new TestSettingsPlayer("P3");
        new ToggleSettingsCommandHandler(this.api, this.messages, SettingsToggleOption.DEATH_MESSAGES, null)
            .execute(p3.asPlayer(), "toggledeathmessages", new String[0]);
        verify(this.api).toggleDeathMessages(p3.asPlayer());

        TestSettingsPlayer p4 = new TestSettingsPlayer("P4");
        new ToggleSettingsCommandHandler(this.api, this.messages, SettingsToggleOption.FOUND_ORE, null)
            .execute(p4.asPlayer(), "togglefoundore", new String[0]);
        verify(this.api).toggleFoundOre(p4.asPlayer());

        TestSettingsPlayer p5 = new TestSettingsPlayer("P5");
        new ToggleSettingsCommandHandler(this.api, this.messages, SettingsToggleOption.LIGHTNING, null)
            .execute(p5.asPlayer(), "togglelightning", new String[0]);
        verify(this.api).toggleLightning(p5.asPlayer());

        TestSettingsPlayer p6 = new TestSettingsPlayer("P6");
        new ToggleSettingsCommandHandler(this.api, this.messages, SettingsToggleOption.SCOREBOARD, null)
            .execute(p6.asPlayer(), "togglescoreboard", new String[0]);
        verify(this.api).toggleScoreboard(p6.asPlayer());
    }

    @Test
    void toggleNullPermissionCastsRemoteAndTabFallback() {
        ToggleSettingsCommandHandler toggle = new ToggleSettingsCommandHandler(this.api, this.messages,
            SettingsToggleOption.PUBLIC_CHAT, null);
        CommandSender remote = mock(CommandSender.class);
        assertThrows(ClassCastException.class,
            () -> toggle.execute(remote, "togglechat", new String[0]));
        assertTrue(toggle.tabComplete(this.player.asPlayer(), "togglechat", new String[]{""}).isEmpty());
        assertTrue(toggle.tabComplete(this.player.asPlayer(), "togglechat", new String[0]).isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }
}
