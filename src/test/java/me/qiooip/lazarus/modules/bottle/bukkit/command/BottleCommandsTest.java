package me.qiooip.lazarus.modules.bottle.bukkit.command;

import me.qiooip.lazarus.modules.bottle.api.BottleApi;
import me.qiooip.lazarus.modules.bottle.api.BottleMessage;
import me.qiooip.lazarus.modules.bottle.support.FakeBottleFormatter;
import me.qiooip.lazarus.modules.bottle.support.FakeBottleItems;
import me.qiooip.lazarus.modules.bottle.support.FakeBottleMessages;
import me.qiooip.lazarus.modules.bottle.support.TestBottlePlayer;
import me.qiooip.lazarus.modules.bottle.support.TestConsoleSender;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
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

class BottleCommandsTest {

    private BottleApi api;
    private FakeBottleMessages messages;
    private FakeBottleItems items;
    private FakeBottleFormatter formatter;
    private BottleCommandHandler bottle;
    private FillBottleCommandHandler fillBottle;
    private TestBottlePlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(BottleApi.class);
        this.messages = new FakeBottleMessages();
        this.items = new FakeBottleItems();
        this.formatter = new FakeBottleFormatter();
        this.bottle = new BottleCommandHandler(this.api, this.messages, this.items, this.formatter);
        this.fillBottle = new FillBottleCommandHandler(this.api, this.messages);
        this.player = new TestBottlePlayer("Player");
    }

    @Test
    void consoleRejectedBeforePermissionForBothCommands() {
        TestConsoleSender console = new TestConsoleSender();
        this.bottle.execute(console, "bottle", new String[]{"5"});
        assertEquals(Collections.singletonList("P" + BottleMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());
        console.clearMessages();
        this.fillBottle.execute(console, "fillbottle", new String[0]);
        assertEquals(Collections.singletonList("P" + BottleMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void permissionDeniedBeforeUsageForBothCommands() {
        this.bottle.execute(this.player.asPlayer(), "bottle", new String[0]);
        assertEquals(Collections.singletonList("P" + BottleMessage.COMMANDS_NO_PERMISSION),
            this.player.messages());
        this.player.clearMessages();
        this.fillBottle.execute(this.player.asPlayer(), "fillbottle", new String[0]);
        assertEquals(Collections.singletonList("P" + BottleMessage.COMMANDS_NO_PERMISSION),
            this.player.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void nonConsoleNonPlayerCastsLikeLegacyBaseCommand() {
        CommandSender remote = mock(CommandSender.class);
        when(remote.hasPermission("lazarus.bottle")).thenReturn(true);
        when(remote.hasPermission("lazarus.fillbottle")).thenReturn(true);
        assertThrows(ClassCastException.class,
            () -> this.bottle.execute(remote, "bottle", new String[]{"5"}));
        assertThrows(ClassCastException.class,
            () -> this.fillBottle.execute(remote, "fillbottle", new String[0]));
        verifyNoInteractions(this.api);
    }

    @Test
    void bottleValidatesUsageNumberAvailabilityAndAddsItem() {
        TestBottlePlayer granted = new TestBottlePlayer("Granted").permission("lazarus.bottle");
        this.bottle.execute(granted.asPlayer(), "bottle", new String[0]);
        assertEquals(Collections.singletonList("P" + BottleMessage.BOTTLE_USAGE), granted.messages());
        granted.clearMessages();

        this.formatter.result = false;
        this.bottle.execute(granted.asPlayer(), "bottle", new String[]{"abc"});
        assertEquals(Collections.singletonList("P" + BottleMessage.COMMANDS_INVALID_NUMBER),
            granted.messages());
        assertEquals(Collections.singletonList("abc"), this.formatter.calls);
        verifyNoInteractions(this.api);
        granted.clearMessages();

        this.formatter.result = true;
        this.messages.put(BottleMessage.BOTTLE_NOT_ENOUGH_LEVELS, "NEED <level>");
        when(this.api.getBottle(granted.asPlayer(), 5)).thenReturn(null);
        this.bottle.execute(granted.asPlayer(), "bottle", new String[]{"-5"});
        assertEquals(Collections.singletonList("PNEED 5"), granted.messages());

        granted.clearMessages();
        ItemStack expected = mock(ItemStack.class);
        granted.level(10);
        when(this.api.getBottle(granted.asPlayer(), 7)).thenReturn(expected);
        this.bottle.execute(granted.asPlayer(), "bottle", new String[]{"7", "extra"});
        assertEquals(3, granted.level());
        assertEquals(1, this.items.added.size());
        assertSame(granted.asPlayer(), this.items.added.get(0).player);
        assertSame(expected, this.items.added.get(0).item);
        assertTrue(granted.messages().isEmpty());
    }

    @Test
    void fillBottleDelegatesAndIgnoresArguments() {
        TestBottlePlayer granted = new TestBottlePlayer("Granted").permission("lazarus.fillbottle");
        this.fillBottle.execute(granted.asPlayer(), "fillbottle", new String[]{"extra"});
        verify(this.api).fillWaterBottles(granted.asPlayer());
    }

    @Test
    void tabCompletionRequiresPermissionAndHandlesNoArguments() {
        TestConsoleSender denied = new TestConsoleSender();
        assertTrue(this.bottle.tabComplete(denied, "bottle", new String[]{""}).isEmpty());
        assertTrue(this.fillBottle.tabComplete(denied, "fillbottle", new String[]{""}).isEmpty());
        TestConsoleSender allowed = new TestConsoleSender("lazarus.bottle", "lazarus.fillbottle");
        assertTrue(this.bottle.tabComplete(allowed, "bottle", new String[0]).isEmpty());
        assertTrue(this.fillBottle.tabComplete(allowed, "fillbottle", new String[0]).isEmpty());
        assertTrue(allowed.getMessages().isEmpty());
    }
}
