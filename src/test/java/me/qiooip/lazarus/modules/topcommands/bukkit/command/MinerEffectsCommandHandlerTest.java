package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMinerEffects;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.TestConsoleSender;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinerEffectsCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private FakeTopCommandsMinerEffects minerEffects;
    private MinerEffectsCommandHandler handler;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.scheduler = new FakeTopCommandsScheduler();
        this.minerEffects = new FakeTopCommandsMinerEffects();
        this.handler = new MinerEffectsCommandHandler(this.messages, this.scheduler,
            this.minerEffects);
    }

    @Test
    void presentMinerDelegatesSenderForPlayerAndConsole() {
        TestPlayer player = new TestPlayer("Player");
        assertTrue(this.handler.execute(player.asPlayer(), "minereffects", new String[0]));
        assertEquals(Collections.singletonList(player.asPlayer()), this.minerEffects.senders);
        assertEquals(1, this.minerEffects.calls);

        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console.asSender(), "minereffect", new String[] {"extra"}));
        assertEquals(2, this.minerEffects.calls);
        assertEquals(player.asPlayer(), this.minerEffects.senders.get(0));
        assertEquals(console.asSender(), this.minerEffects.senders.get(1));
        assertEquals(0, this.scheduler.calls);
    }

    @Test
    void missingMinerSendsNothing() {
        this.minerEffects.present = false;
        TestPlayer player = new TestPlayer("Player");
        assertTrue(this.handler.execute(player.asPlayer(), "minereffects", new String[0]));
        assertEquals(1, this.minerEffects.calls);
        assertTrue(this.minerEffects.senders.isEmpty());
        assertTrue(player.messages().isEmpty());
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        assertNull(this.handler.tabComplete(new TestConsoleSender().asSender(), "minereffects",
            new String[0]));
    }
}
