package me.qiooip.lazarus.modules.hologram.bukkit.command;

import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramMessages;
import me.qiooip.lazarus.modules.hologram.support.TestConsoleSender;
import me.qiooip.lazarus.modules.hologram.support.TestPlayer;
import org.bukkit.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class HologramCommandExecutorTest {

    private HologramApi api;
    private FakeHologramMessages messages;
    private HologramCommandExecutor executor;
    private TestPlayer admin;
    private TestConsoleSender console;
    private TestConsoleSender consoleWithPermission;

    @BeforeEach
    void setUp() {
        this.api = mock(HologramApi.class);
        this.messages = new FakeHologramMessages();
        this.executor = new HologramCommandExecutor(this.api, this.messages);
        this.admin = new TestPlayer("Admin", mock(World.class)).permission("lazarus.holograms");
        this.console = new TestConsoleSender();
        this.consoleWithPermission = new TestConsoleSender("lazarus.holograms");
    }

    @Test
    void noArgsUsesCapturedUsageListsBasedOnPermission() {
        this.executor.execute(this.consoleWithPermission, "hologram", new String[0]);
        assertEquals(Arrays.asList("A1", "A2"), this.consoleWithPermission.getMessages());

        this.messages.adminUsage = Arrays.asList("changed-1", "changed-2");
        this.messages.playerUsage = Collections.singletonList("changed-player");
        this.consoleWithPermission.clearMessages();
        this.executor.execute(this.consoleWithPermission, "hologram", new String[0]);
        assertEquals(Arrays.asList("A1", "A2"), this.consoleWithPermission.getMessages());

        this.executor.execute(this.console, "hologram", new String[0]);
        assertEquals(Collections.singletonList("PNOPERM"), this.console.getMessages());
        this.console.clearMessages();
        this.executor.execute(this.console, "hologram", new String[0]);
        assertEquals(Collections.singletonList("PNOPERM"), this.console.getMessages());
    }

    @Test
    void unknownSubcommandUsesSnapshotPrefixAndLiveMessage() {
        this.messages.prefix = "X";
        this.messages.put(HologramMessage.COMMANDS_COMMAND_NOT_FOUND, "NF:<command>");

        assertTrue(this.executor.execute(this.console, "hologram", new String[] {"Missing"}));

        assertEquals(Collections.singletonList("PNF:Missing"), this.console.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void playerOnlyAndPermissionChecksRunBeforeArgumentsForEverySubcommand() {
        assertTrue(this.executor.execute(this.console, "hologram", new String[] {"create"}));
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), this.console.getMessages());

        this.console.clearMessages();
        assertTrue(this.executor.execute(this.consoleWithPermission, "hologram", new String[] {"teleport"}));
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), this.consoleWithPermission.getMessages());

        this.consoleWithPermission.clearMessages();
        assertTrue(this.executor.execute(this.consoleWithPermission, "hologram", new String[] {"teleporthere", "1"}));
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), this.consoleWithPermission.getMessages());

        this.console.clearMessages();
        assertTrue(this.executor.execute(this.console, "hologram", new String[] {"list"}));
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), this.console.getMessages());

        this.console.clearMessages();
        assertTrue(this.executor.execute(this.console, "hologram", new String[] {"delete", "1"}));
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), this.console.getMessages());

        TestPlayer noPermission = new TestPlayer("Plain", mock(World.class));
        assertTrue(this.executor.execute(noPermission.asPlayer(), "hologram", new String[] {"addline", "1", "x"}));
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), noPermission.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void usageMessagesMixCapturedAndLivePrefixesAsLegacyDoes() {
        this.messages.prefix = "X";
        this.messages.put(HologramMessage.CREATE_USAGE, "CREATE");
        this.messages.put(HologramMessage.ADD_LINE_USAGE, "ADD");
        this.messages.put(HologramMessage.INSERT_LINE_USAGE, "INSERT");
        this.messages.put(HologramMessage.REMOVE_LINE_USAGE, "REMOVE");
        this.messages.put(HologramMessage.UPDATE_LINE_USAGE, "UPDATE");
        this.messages.put(HologramMessage.DELETE_USAGE, "DELETE");
        this.messages.put(HologramMessage.TELEPORT_HERE_USAGE, "TELEPORTHERE");

        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"create"});
        assertEquals(Collections.singletonList("XCREATE"), this.admin.messages());
        this.admin.clearMessages();
        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"addline", "1"});
        assertEquals(Collections.singletonList("XADD"), this.admin.messages());
        this.admin.clearMessages();
        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"insertline", "1", "2"});
        assertEquals(Collections.singletonList("XINSERT"), this.admin.messages());
        this.admin.clearMessages();
        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"removeline", "1"});
        assertEquals(Collections.singletonList("XREMOVE"), this.admin.messages());
        this.admin.clearMessages();
        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"updateline", "1", "2"});
        assertEquals(Collections.singletonList("XUPDATE"), this.admin.messages());
        this.admin.clearMessages();
        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"delete"});
        assertEquals(Collections.singletonList("PDELETE"), this.admin.messages());
        this.admin.clearMessages();
        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"teleport"});
        assertEquals(Collections.singletonList("PTELEPORTHERE"), this.admin.messages());
        this.admin.clearMessages();
        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"teleporthere"});
        assertEquals(Collections.singletonList("PTELEPORTHERE"), this.admin.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void invalidNumbersUseCapturedPrefixAndDoNotCallApi() {
        this.messages.prefix = "X";
        this.messages.put(HologramMessage.COMMANDS_INVALID_NUMBER, "INVALID");

        String[][] commands = {
            {"addline", "abc", "text"},
            {"insertline", "1", "abc", "text"},
            {"insertline", "abc", "1", "text"},
            {"removeline", "abc", "1"},
            {"removeline", "1", "abc"},
            {"updateline", "abc", "1", "text"},
            {"updateline", "1", "abc", "text"},
            {"delete", "abc"},
            {"delete", "99999999999"},
            {"teleport", "abc"},
            {"teleporthere", "abc"}
        };

        for(String[] command : commands) {
            this.admin.clearMessages();
            this.executor.execute(this.admin.asPlayer(), "hologram", command);
            assertEquals(Collections.singletonList("PINVALID"), this.admin.messages());
        }
        verifyNoInteractions(this.api);
    }

    @Test
    void createDelegatesPlayerAndFirstParameterIgnoringExtraArgs() {
        assertTrue(this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"create", "normal", "extra"}));

        verify(this.api).createHologram(this.admin.asPlayer(), "normal");
    }

    @Test
    void lineCommandsParseAbsoluteIdsAndJoinRemainingText() {
        this.executor.execute(this.admin.asPlayer(), "hologram",
            new String[] {"addline", "-2", "hello", "world"});
        verify(this.api).addHologramLine(this.admin.asPlayer(), 2, "hello world");

        this.executor.execute(this.admin.asPlayer(), "hologram",
            new String[] {"addline", "+3", "EMPTY"});
        verify(this.api).addHologramLine(this.admin.asPlayer(), 3, "EMPTY");

        this.executor.execute(this.admin.asPlayer(), "hologram",
            new String[] {"insertline", "-2", "-3", "a", "b"});
        verify(this.api).insertHologramLine(this.admin.asPlayer(), 2, 3, "a b");

        this.executor.execute(this.admin.asPlayer(), "hologram",
            new String[] {"updateline", "2", "3", "x", "y"});
        verify(this.api).updateHologramLine(this.admin.asPlayer(), 2, 3, "x y");

        this.executor.execute(this.admin.asPlayer(), "hologram",
            new String[] {"removeline", "-2", "-4"});
        verify(this.api).removeHologramLine(this.admin.asPlayer(), 2, 4);

        this.executor.execute(this.admin.asPlayer(), "hologram",
            new String[] {"addline", "-2147483648", "t"});
        verify(this.api).addHologramLine(this.admin.asPlayer(), Integer.MIN_VALUE, "t");

        this.executor.execute(this.admin.asPlayer(), "hologram",
            new String[] {"updateline", "-2", "-3", "EMPTY"});
        verify(this.api).updateHologramLine(this.admin.asPlayer(), 2, 3, "EMPTY");
    }

    @Test
    void deleteAndTeleportUseRawIdsAndSupportAliasesAndCaseInsensitiveNames() {
        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"remove", "-3"});
        verify(this.api).deleteHologram(this.admin.asPlayer(), -3);

        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"DELETE", "-2147483648"});
        verify(this.api).deleteHologram(this.admin.asPlayer(), Integer.MIN_VALUE);

        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"tp", "-5"});
        verify(this.api).teleportToTheHologram(this.admin.asPlayer(), -5);

        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"TPHERE", "7"});
        verify(this.api).teleportHologram(this.admin.asPlayer(), 7);

        this.executor.execute(this.admin.asPlayer(), "hologram", new String[] {"list", "ignored"});
        verify(this.api).listAllHolograms(this.admin.asPlayer());
    }

    @Test
    void tabCompleteFiltersByPrefixAndPermissionWithoutAliases() {
        assertNull(this.executor.tabComplete(this.console, "hologram", new String[0]));
        assertNull(this.executor.tabComplete(this.console, "hologram", new String[] {"a", "b"}));

        List<String> all = this.executor.tabComplete(this.admin.asPlayer(), "hologram", new String[] {""});
        assertEquals(Arrays.asList("addline", "create", "delete", "insertline", "list",
            "removeline", "teleport", "teleporthere", "updateline"), all);

        assertEquals(Arrays.asList("teleport", "teleporthere"),
            this.executor.tabComplete(this.admin.asPlayer(), "hologram", new String[] {"t"}));
        assertEquals(Collections.singletonList("delete"),
            this.executor.tabComplete(this.admin.asPlayer(), "hologram", new String[] {"DEL"}));
        assertTrue(this.executor.tabComplete(this.admin.asPlayer(), "hologram", new String[] {"tp"}).isEmpty());
        assertTrue(this.executor.tabComplete(this.console, "hologram", new String[] {""}).isEmpty());
    }

    @Test
    void disableClearsSubcommands() {
        this.executor.disable();

        assertTrue(this.executor.tabComplete(this.admin.asPlayer(), "hologram", new String[] {""}).isEmpty());
        this.consoleWithPermission.clearMessages();
        this.executor.execute(this.consoleWithPermission, "hologram", new String[] {"list"});
        assertEquals(Collections.singletonList("PCOMMANDS_COMMAND_NOT_FOUND list"),
            this.consoleWithPermission.getMessages());
    }
}
