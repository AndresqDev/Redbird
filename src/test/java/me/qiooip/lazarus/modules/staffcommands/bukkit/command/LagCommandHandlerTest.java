package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffClock;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMemory;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffServer;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LagCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffServer server = new FakeStaffServer();
    private final FakeStaffClock clock = new FakeStaffClock();
    private final FakeStaffMemory memory = new FakeStaffMemory();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final LagCommandHandler handler = new LagCommandHandler(this.messages, this.server, this.clock,
        this.memory, this.formatting);

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "lag", new String[0]));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void sendsTpsUptimeMemoryAndWorldLinesInOrder() {
        World first = mock(World.class);
        World second = mock(World.class);
        when(first.getName()).thenReturn("world1");
        when(first.getLoadedChunks()).thenReturn(new Chunk[2]);
        when(first.getEntities()).thenReturn(Arrays.asList(mock(Entity.class), mock(Entity.class),
            mock(Entity.class)));
        when(second.getName()).thenReturn("world2");
        when(second.getLoadedChunks()).thenReturn(new Chunk[0]);
        when(second.getEntities()).thenReturn(Collections.emptyList());
        this.server.worlds.addAll(Arrays.asList(first, second));
        this.server.tps = 18.567;
        this.clock.startTime = 1000L;
        this.clock.currentTimeMillis = 5000L;
        this.memory.maxMemoryMb = 100;
        this.memory.allocatedMemoryMb = 50;
        this.memory.freeMemoryMb = 25;
        this.messages.lagWorldFormat = "<world>|<loaded_chunks>|<entities>";
        this.messages.lagMessage = Arrays.asList(
            "1:<tps>:<uptime>:<max_memory>:<allocated_memory>:<free_memory>:<worlds>",
            "2:<tps>");
        TestSender console = TestSender.console("lazarus.lag");

        assertTrue(this.handler.execute(console.sender(), "lag", new String[] { "ignored" }));

        assertEquals(Arrays.asList(
            "1:18.57:D(4000):100:50:25:world1|2|3\nworld2|0|0",
            "2:18.57"), console.messages());
        assertEquals(1, this.clock.currentCalls);
        assertEquals(1, this.clock.startCalls);
        assertEquals(Collections.singletonList(4000L), this.formatting.durationInputs);
        assertEquals(2, this.memory.maxCalls);
        assertEquals(2, this.memory.allocatedCalls);
        assertEquals(2, this.memory.freeCalls);
    }

    @Test
    void capsTpsAtTwentyAndRoundsToTwoDecimals() {
        this.server.tps = 25.999;
        this.clock.currentTimeMillis = 1000L;
        this.clock.startTime = 1000L;
        this.memory.maxMemoryMb = 1;
        this.memory.allocatedMemoryMb = 2;
        this.memory.freeMemoryMb = 3;
        this.messages.lagMessage = Collections.singletonList("<tps>:<worlds>");
        TestSender player = TestSender.player("Player", "lazarus.lag");

        this.handler.execute(player.sender(), "lag", new String[0]);

        assertEquals(Arrays.asList("20.0:"), player.messages());
        assertEquals(1, this.memory.maxCalls);
        assertEquals(1, this.memory.allocatedCalls);
        assertEquals(1, this.memory.freeCalls);
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Player", "lazarus.lag").sender(), "lag", new String[] { "" }));
    }
}
