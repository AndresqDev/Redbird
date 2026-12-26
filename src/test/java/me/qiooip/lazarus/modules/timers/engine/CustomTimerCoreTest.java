package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class CustomTimerCoreTest {

    private TimersTestFixture fixture;
    private CustomTimerCore core;
    private CommandSender sender;

    @BeforeEach
    void setUp() {
        this.fixture = new TimersTestFixture();
        this.core = this.fixture.newService().customTimer();
        this.sender = mock(CommandSender.class);
        org.mockito.Mockito.when(this.sender.getName()).thenReturn("Player");
    }

    @Test
    void activateBuildsPlaceholderSchedulesAndBroadcasts() {
        this.core.activate(this.sender, new String[] { "start", "Alpha", "&aHello", "World", "30" }, 30);

        assertTrue(this.fixture.broadcasts.messages.get(0).contains("§aHello World"));
        assertEquals(1, this.fixture.executor.tasks.size());
        assertEquals(30000L, this.fixture.executor.tasks.get(0).dueMillis);
        assertEquals(1, this.core.snapshots().size());
        assertEquals("Alpha", this.core.snapshots().get(0).name());
        assertEquals("§aHello World ", this.core.snapshots().get(0).placeholder());
        assertEquals("MILLIS_TO_MINUTES@30000", this.core.snapshots().get(0).dynamicTimeLeft());
    }

    @Test
    void activateJoinsOnlyMiddleArgumentsAndRemovesColonFromBroadcastName() {
        this.core.activate(this.sender, new String[] { "start", "Colon", "&bA", ":", "B", "10" }, 10);
        assertEquals("P:custom-started-§bA  B-Player", this.fixture.broadcasts.messages.get(0));
        assertEquals("§bA : B ", this.core.snapshots().get(0).placeholder());
    }

    @Test
    void activateUsesSenderNameAtBroadcastTimeAndAppendsTrailingSpace() {
        CommandSender named = mock(CommandSender.class);
        org.mockito.Mockito.when(named.getName()).thenReturn("Admin");
        this.core.activate(named, new String[] { "start", "MyTimer", "&eTimer", "45" }, 45);
        assertEquals("P:custom-started-§eTimer-Admin", this.fixture.broadcasts.messages.get(0));
        assertEquals("§eTimer ", this.core.snapshots().get(0).placeholder());
        assertEquals(45000L, this.fixture.executor.tasks.get(0).dueMillis);
    }

    @Test
    void listShowsOneBasedIndexesHeaderAndFooter() {
        this.core.activate(this.sender, new String[] { "start", "First", "&aOne", "30" }, 30);
        this.core.activate(this.sender, new String[] { "start", "Second", "&bTwo", "60" }, 60);
        List<String> lines = new ArrayList<>();
        org.mockito.Mockito.doAnswer(invocation -> {
            lines.add(invocation.getArgument(0));
            return null;
        }).when(this.sender).sendMessage(org.mockito.ArgumentMatchers.anyString());

        this.core.listActiveTimers(this.sender);

        assertEquals(Arrays.asList(
            "header-1", "header-2",
            "list-1-First-§aOne ",
            "list-2-Second-§bTwo ",
            "footer-1"), lines);
    }

    @Test
    void cancelIsCaseInsensitiveAndRemovesFirstMatchWithoutCancelMessageOnFailure() {
        CommandSender admin = mock(CommandSender.class);
        org.mockito.Mockito.when(admin.getName()).thenReturn("Admin");
        this.core.activate(admin, new String[] { "start", "Alpha", "&aOne", "30" }, 30);

        assertFalse(this.core.cancel(admin, "Missing"));
        assertTrue(this.fixture.broadcasts.messages.size() == 1);

        assertTrue(this.core.cancel(admin, "alpha"));
        assertTrue(this.core.snapshots().isEmpty());
        assertTrue(this.fixture.executor.tasks.get(0).cancelled);
        assertEquals("P:custom-stopped-§aOne -Admin", this.fixture.broadcasts.messages.get(1));
    }

    @Test
    void cancelWithNullSenderAndMissingTimerReturnsFalse() {
        assertFalse(this.core.cancel(null, "Missing"));
    }

    @Test
    void duplicatesAllowedAndExpiryRemovesFirstCaseInsensitiveEntry() {
        CommandSender admin = mock(CommandSender.class);
        org.mockito.Mockito.when(admin.getName()).thenReturn("Admin");
        this.core.activate(admin, new String[] { "start", "Alpha", "&aLong", "100" }, 100);
        this.core.activate(admin, new String[] { "start", "alpha", "&bShort", "1" }, 1);
        assertEquals(2, this.core.snapshots().size());
        this.fixture.executor.advance(1000);

        assertEquals(1, this.core.snapshots().size());
        assertEquals("alpha", this.core.snapshots().get(0).name());
        assertEquals("§bShort ", this.core.snapshots().get(0).placeholder());
        assertEquals("MILLIS_TO_MINUTES@0", this.core.snapshots().get(0).dynamicTimeLeft());
        assertEquals(99000L, this.fixture.executor.tasks.get(0).getDelay(java.util.concurrent.TimeUnit.MILLISECONDS));
    }

    @Test
    void snapshotsSwitchToHoursAtOneHourThreshold() {
        CommandSender admin = mock(CommandSender.class);
        org.mockito.Mockito.when(admin.getName()).thenReturn("Admin");
        this.core.activate(admin, new String[] { "start", "Hour", "&cHour", "3600" }, 3600);
        assertEquals("MILLIS_TO_HOURS@3600000", this.core.snapshots().get(0).dynamicTimeLeft());
        this.core.activate(admin, new String[] { "start", "Hour2", "&cHour2", "3599" }, 3599);
        assertEquals("MILLIS_TO_MINUTES@3599000", this.core.snapshots().get(1).dynamicTimeLeft());
    }

    @Test
    void disableCancelsAllFuturesAndClearsWithoutEvents() {
        CommandSender admin = mock(CommandSender.class);
        org.mockito.Mockito.when(admin.getName()).thenReturn("Admin");
        this.core.activate(admin, new String[] { "start", "A", "&aA", "10" }, 10);
        this.core.activate(admin, new String[] { "start", "B", "&bB", "20" }, 20);

        this.core.disable();

        assertTrue(this.core.snapshots().isEmpty());
        assertTrue(this.fixture.executor.tasks.get(0).cancelled);
        assertTrue(this.fixture.executor.tasks.get(1).cancelled);
        assertTrue(this.fixture.events.activations.isEmpty());
        assertTrue(this.fixture.events.cancels.isEmpty());
    }

    @Test
    void expiryRunsOnlyRemovalAndDoesNotBroadcast() {
        CommandSender admin = mock(CommandSender.class);
        org.mockito.Mockito.when(admin.getName()).thenReturn("Admin");
        this.core.activate(admin, new String[] { "start", "A", "&aA", "10" }, 10);
        int before = this.fixture.broadcasts.messages.size();
        this.fixture.executor.advance(10000);
        assertTrue(this.core.snapshots().isEmpty());
        assertEquals(before, this.fixture.broadcasts.messages.size());
    }
}
