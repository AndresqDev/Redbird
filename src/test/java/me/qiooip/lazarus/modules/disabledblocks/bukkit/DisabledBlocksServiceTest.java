package me.qiooip.lazarus.modules.disabledblocks.bukkit;

import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksMessage;
import me.qiooip.lazarus.modules.disabledblocks.support.FakeDisabledBlocksFormatter;
import me.qiooip.lazarus.modules.disabledblocks.support.FakeDisabledBlocksMessages;
import me.qiooip.lazarus.modules.disabledblocks.support.FakeDisabledBlocksSettings;
import me.qiooip.lazarus.modules.disabledblocks.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.disabledblocks.support.TestBukkitServer;
import me.qiooip.lazarus.modules.disabledblocks.support.TestDisabledBlocksPlayer;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DisabledBlocksServiceTest {

    private FakeDisabledBlocksSettings settings;
    private FakeDisabledBlocksMessages messages;
    private FakeDisabledBlocksFormatter formatter;
    private FakeListenerRegistrar listeners;
    private DisabledBlocksService service;
    private TestDisabledBlocksPlayer player;

    @BeforeEach
    void setUp() {
        this.settings = new FakeDisabledBlocksSettings();
        this.messages = new FakeDisabledBlocksMessages();
        this.formatter = new FakeDisabledBlocksFormatter();
        this.listeners = new FakeListenerRegistrar();
        this.service = new DisabledBlocksService(this.settings, this.messages, this.formatter, this.listeners);
        this.player = new TestDisabledBlocksPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private BlockPlaceEvent place(Material material) {
        Block block = mock(Block.class);
        when(block.getType()).thenReturn(material);
        return new BlockPlaceEvent(block, mock(BlockState.class), block, mock(ItemStack.class),
            this.player.asPlayer(), true);
    }

    @Test
    void startStopRegisterUnregisterOnceAndListenerFailure() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());

        FakeListenerRegistrar failedListeners = new FakeListenerRegistrar();
        failedListeners.failOnRegisterCall = 0;
        DisabledBlocksService failed = new DisabledBlocksService(this.settings, this.messages,
            this.formatter, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void disabledMaterialCancelledWithFormattedMessageForNonOp() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            this.settings.disabled.add(Material.COMMAND);
            this.formatter.names.put(Material.COMMAND, "CommandBlock");
            BlockPlaceEvent event = this.place(Material.COMMAND);

            this.service.onBlockPlace(event);

            assertTrue(event.isCancelled());
            assertEquals(Collections.singletonList(Material.COMMAND), this.settings.checked);
            assertEquals(Collections.singletonList(Material.COMMAND), this.formatter.formatted);
            assertEquals(Collections.singletonList("P" + DisabledBlocksMessage.BLOCKS_PLACEMENT_DISABLED
                .name().replace("<block>", "CommandBlock")), this.player.messages());
        }
    }

    @Test
    void messageReplacesEveryBlockPlaceholderAndKeepsPrefix() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            this.settings.disabled.add(Material.BEDROCK);
            this.formatter.names.put(Material.BEDROCK, "Bedrock");
            this.messages.prefix = "PRE:";
            this.messages.put(DisabledBlocksMessage.BLOCKS_PLACEMENT_DISABLED,
                "No <block> at <block>");
            BlockPlaceEvent event = this.place(Material.BEDROCK);

            this.service.onBlockPlace(event);

            assertTrue(event.isCancelled());
            assertEquals(Collections.singletonList("PRE:No Bedrock at Bedrock"), this.player.messages());
        }
    }

    @Test
    void opBypassesSettingsFormatterAndMessage() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            this.settings.disabled.add(Material.COMMAND);
            this.player.op(true);
            BlockPlaceEvent event = this.place(Material.COMMAND);

            this.service.onBlockPlace(event);

            assertFalse(event.isCancelled());
            assertTrue(this.settings.checked.isEmpty());
            assertTrue(this.formatter.formatted.isEmpty());
            assertTrue(this.player.messages().isEmpty());
        }
    }

    @Test
    void allowedMaterialChecksSettingsButDoesNotFormatOrMessage() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            BlockPlaceEvent event = this.place(Material.STONE);

            this.service.onBlockPlace(event);

            assertFalse(event.isCancelled());
            assertEquals(Collections.singletonList(Material.STONE), this.settings.checked);
            assertTrue(this.formatter.formatted.isEmpty());
            assertTrue(this.player.messages().isEmpty());
        }
    }

    @Test
    void settingsFormatterAndMessagesAreReadLiveOnEachEvent() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            this.settings.disabled.add(Material.COMMAND);
            this.formatter.names.put(Material.COMMAND, "First");
            BlockPlaceEvent first = this.place(Material.COMMAND);
            this.service.onBlockPlace(first);
            assertEquals(Collections.singletonList("P" + DisabledBlocksMessage.BLOCKS_PLACEMENT_DISABLED
                .name().replace("<block>", "First")), this.player.messages());

            this.player.clearMessages();
            this.formatter.names.put(Material.COMMAND, "Second");
            this.messages.prefix = "L:";
            this.messages.put(DisabledBlocksMessage.BLOCKS_PLACEMENT_DISABLED, "Denied <block>");
            BlockPlaceEvent second = this.place(Material.COMMAND);
            this.service.onBlockPlace(second);
            assertEquals(Collections.singletonList("L:Denied Second"), this.player.messages());
            assertTrue(first.isCancelled());
            assertTrue(second.isCancelled());
        }
    }

    @Test
    void eventHandlerAnnotationMatchesLegacy() throws Exception {
        Method method = DisabledBlocksService.class.getMethod("onBlockPlace", BlockPlaceEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);

        assertEquals(EventPriority.LOWEST, annotation.priority());
        assertEquals(true, annotation.ignoreCancelled());
    }
}
