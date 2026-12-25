package me.qiooip.lazarus.modules.blockedcommands.bukkit;

import me.qiooip.lazarus.modules.blockedcommands.support.FakeBlockedCommandsMessages;
import me.qiooip.lazarus.modules.blockedcommands.support.FakeBlockedCommandsSettings;
import me.qiooip.lazarus.modules.blockedcommands.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.blockedcommands.support.TestBlockedCommandsPlayer;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockedCommandsServiceTest {

    private FakeBlockedCommandsSettings settings;
    private FakeBlockedCommandsMessages messages;
    private FakeListenerRegistrar listeners;
    private BlockedCommandsService service;
    private TestBlockedCommandsPlayer player;

    @BeforeEach
    void setUp() {
        this.settings = new FakeBlockedCommandsSettings();
        this.messages = new FakeBlockedCommandsMessages();
        this.listeners = new FakeListenerRegistrar();
        this.service = new BlockedCommandsService(this.settings, this.messages, this.listeners);
        this.player = new TestBlockedCommandsPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private PlayerCommandPreprocessEvent event(String message) {
        return new PlayerCommandPreprocessEvent(this.player.asPlayer(), message, new HashSet<>());
    }

    @Test
    void startStopRegisterAndUnregisterOnce() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        BlockedCommandsService failed = new BlockedCommandsService(this.settings, this.messages, this.listeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void bypassPermissionSkipsColonAndBlockedChecks() {
        this.player.permission("lazarus.blockedcommands.bypass");
        PlayerCommandPreprocessEvent colon = this.event("/minecraft:op");
        this.service.onPlayerCommandPreprocess(colon);
        assertFalse(colon.isCancelled());

        PlayerCommandPreprocessEvent blocked = this.event("/op");
        this.service.onPlayerCommandPreprocess(blocked);
        assertFalse(blocked.isCancelled());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void colonCommandIsBlockedBeforeListCheck() {
        this.settings.blockedCommands = Collections.singletonList("/minecraft:op");
        PlayerCommandPreprocessEvent event = this.event("/minecraft:op extra");

        this.service.onPlayerCommandPreprocess(event);

        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList("PCOLON"), this.player.messages());
    }

    @Test
    void colonCommandFallsThroughWhenColonCheckDisabled() {
        this.settings.disableColon = false;
        PlayerCommandPreprocessEvent allowed = this.event("/minecraft:op extra");
        this.service.onPlayerCommandPreprocess(allowed);
        assertFalse(allowed.isCancelled());
        assertTrue(this.player.messages().isEmpty());

        this.settings.blockedCommands = Collections.singletonList("/minecraft:op");
        PlayerCommandPreprocessEvent blocked = this.event("/minecraft:op extra");
        this.service.onPlayerCommandPreprocess(blocked);
        assertTrue(blocked.isCancelled());
        assertEquals(Collections.singletonList("PBLOCKED"), this.player.messages());
    }

    @Test
    void blockedCommandsMatchFirstTokenCaseInsensitively() {
        PlayerCommandPreprocessEvent upper = this.event("/OP extra");
        this.service.onPlayerCommandPreprocess(upper);
        assertTrue(upper.isCancelled());
        assertEquals(Collections.singletonList("PBLOCKED"), this.player.messages());

        this.player.clearMessages();
        PlayerCommandPreprocessEvent prefix = this.event("/opx");
        this.service.onPlayerCommandPreprocess(prefix);
        assertFalse(prefix.isCancelled());
        assertTrue(this.player.messages().isEmpty());

        this.settings.blockedCommands = java.util.Arrays.asList("/op", "/reload");
        PlayerCommandPreprocessEvent reload = this.event("/ReLoAd");
        this.service.onPlayerCommandPreprocess(reload);
        assertTrue(reload.isCancelled());
        assertEquals(Collections.singletonList("PBLOCKED"), this.player.messages());
    }

    @Test
    void settingsAndMessagesAreReadLive() {
        this.messages.prefix = "LIVE";
        this.messages.disabledCommand = "NO";
        this.settings.blockedCommands = Collections.singletonList("/custom");

        PlayerCommandPreprocessEvent custom = this.event("/CUSTOM arg");
        this.service.onPlayerCommandPreprocess(custom);
        assertTrue(custom.isCancelled());
        assertEquals(Collections.singletonList("LIVENO"), this.player.messages());

        this.player.clearMessages();
        this.messages.colonDisabled = "NOCOLON";
        PlayerCommandPreprocessEvent colon = this.event("/a:b");
        this.service.onPlayerCommandPreprocess(colon);
        assertTrue(colon.isCancelled());
        assertEquals(Collections.singletonList("LIVENOCOLON"), this.player.messages());
    }
}
