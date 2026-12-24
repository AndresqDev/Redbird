package me.qiooip.verification.mockbukkit;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.command.CommandResult;
import org.bukkit.command.PluginCommand;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MockBukkitProbeTest {

    private ServerMock server;

    @BeforeEach
    public void setUp() {
        this.server = MockBukkit.mock();
    }

    @AfterEach
    public void tearDown() {
        if (MockBukkit.isMocked()) {
            MockBukkit.unload();
        }
    }

    @Test
    public void probePluginLifecycleCommandEventAndSchedulerWork() {
        assertTrue(MockBukkit.isMocked());

        ProbePlugin plugin = MockBukkit.load(ProbePlugin.class);

        assertTrue(plugin.wasLoaded());
        assertTrue(plugin.wasEnabled());
        assertFalse(plugin.wasDisabled());
        assertTrue(plugin.isEnabled());

        PluginCommand command = this.server.getPluginCommand("probe");
        assertNotNull(command);
        assertSame(plugin, command.getExecutor());

        CommandResult result = this.server.executeConsole("probe", "argument");
        result.assertSucceeded();
        result.assertResponse(ProbePlugin.PROBE_RESPONSE);

        this.server.getPluginManager().callEvent(new ProbeEvent("payload-1"));
        assertEquals("payload-1", plugin.getLastEventPayload());

        assertEquals(0, plugin.getTicks());
        this.server.getScheduler().performOneTick();
        assertEquals(1, plugin.getTicks());
        assertEquals(1L, this.server.getScheduler().getCurrentTick());

        MockBukkit.unload();

        assertTrue(plugin.wasDisabled());
        assertFalse(plugin.isEnabled());
        assertFalse(MockBukkit.isMocked());
    }
}
