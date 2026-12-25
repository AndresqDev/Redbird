package me.qiooip.lazarus.modules.notes.bukkit.command;

import me.qiooip.lazarus.modules.notes.api.NotesApi;
import me.qiooip.lazarus.modules.notes.api.NotesMessage;
import me.qiooip.lazarus.modules.notes.support.FakeNotesMessages;
import me.qiooip.lazarus.modules.notes.support.TestBukkitServer;
import me.qiooip.lazarus.modules.notes.support.TestConsoleSender;
import me.qiooip.lazarus.modules.notes.support.TestNotesPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class NotesCommandTest {

    private NotesApi api;
    private FakeNotesMessages messages;
    private NotesCommandHandler handler;
    private TestConsoleSender sender;

    @BeforeEach
    void setUp() {
        this.api = mock(NotesApi.class);
        this.messages = new FakeNotesMessages();
        this.handler = new NotesCommandHandler(this.api, this.messages);
        this.sender = new TestConsoleSender("lazarus.notes");
    }

    @Test
    void permissionDeniedChecksBeforeUsage() {
        TestConsoleSender denied = new TestConsoleSender();
        this.messages.prefix = "LIVE";

        this.handler.execute(denied, "notes", new String[0]);

        assertEquals(Collections.singletonList("LIVENO_PERMISSION"), denied.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void usageIsSentForInvalidShapesAndUnknownSubcommands() {
        String[][] invalid = {new String[0], new String[]{"one"}, new String[]{"bogus", "Player"},
            new String[]{"check", "Player", "extra"}, new String[]{"remove", "Player"},
            new String[]{"remove", "Player", "1", "extra"}, new String[]{"add", "Player", "x", "y", "z", "w"}};
        for(int i = 0; i < invalid.length; i++) {
            if(i == 6) continue;
            this.sender.clearMessages();
            this.handler.execute(this.sender, "notes", invalid[i]);
            assertEquals(Arrays.asList("USAGE1", "USAGE2"), this.sender.getMessages(), "args index " + i);
        }
        TestNotesPlayer target = new TestNotesPlayer("Player");
        try(TestBukkitServer server = TestBukkitServer.install()) {
            when(server.server().getPlayer("Player")).thenReturn(target.asPlayer());
            this.sender.clearMessages();
            String[] addArgs = {"add", "Player", "x", "y", "z", "w"};
            this.handler.execute(this.sender, "notes", addArgs);
            verify(this.api).addNote(this.sender, target.asPlayer(), addArgs);
        }
    }

    @Test
    void actionsDelegateForOnlinePlayersAndIgnoreExtraArguments() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestNotesPlayer target = new TestNotesPlayer("Target");
            when(server.server().getPlayer("Target")).thenReturn(target.asPlayer());
            when(server.server().getPlayer("Ghost")).thenReturn(null);
            this.messages.prefix = "LIVE";

            this.handler.execute(this.sender, "notes", new String[]{"check", "Target"});
            verify(this.api).listNotes(this.sender, target.asPlayer());

            this.sender.clearMessages();
            this.handler.execute(this.sender, "notes", new String[]{"REMOVE", "Target", "2"});
            verify(this.api).removeNote(this.sender, target.asPlayer(), "2");

            this.sender.clearMessages();
            String[] addArgs = {"add", "Target", "new", "note"};
            this.handler.execute(this.sender, "notes", addArgs);
            verify(this.api).addNote(this.sender, target.asPlayer(), addArgs);

            this.sender.clearMessages();
            this.handler.execute(this.sender, "notes", new String[]{"check", "Ghost"});
            assertEquals(Collections.singletonList("LIVEOFFLINE Ghost"), this.sender.getMessages());

            this.sender.clearMessages();
            this.handler.execute(this.sender, "notes", new String[]{"remove", "Ghost", "1"});
            assertEquals(Collections.singletonList("LIVEOFFLINE Ghost"), this.sender.getMessages());

            this.sender.clearMessages();
            this.handler.execute(this.sender, "notes", new String[]{"add", "Ghost", "note"});
            assertEquals(Collections.singletonList("LIVEOFFLINE Ghost"), this.sender.getMessages());
        }
    }

    @Test
    void removeWithInvalidNumberStillDelegatesToApi() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestNotesPlayer target = new TestNotesPlayer("Target");
            when(server.server().getPlayer("Target")).thenReturn(target.asPlayer());

            this.handler.execute(this.sender, "notes", new String[]{"remove", "Target", "abc"});

            verify(this.api).removeNote(this.sender, target.asPlayer(), "abc");
            assertEquals(Collections.emptyList(), this.sender.getMessages());
        }
    }

    @Test
    void consoleSenderIsAllowedWhenPermitted() {
        TestConsoleSender console = new TestConsoleSender("lazarus.notes");
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestNotesPlayer target = new TestNotesPlayer("Target");
            when(server.server().getPlayer("Target")).thenReturn(target.asPlayer());
            this.handler.execute(console, "notes", new String[]{"check", "Target"});
            verify(this.api).listNotes(console, target.asPlayer());
        }
    }

    @Test
    void tabCompleteFiltersPermissionAndEmptyArguments() {
        this.messages.put(NotesMessage.COMMANDS_NO_PERMISSION, "DENIED");
        TestConsoleSender denied = new TestConsoleSender();
        assertEquals(Collections.emptyList(), this.handler.tabComplete(denied, "notes", new String[0]));
        assertEquals(Collections.emptyList(), this.handler.tabComplete(denied, "notes", new String[]{""}));
        assertEquals(Collections.emptyList(), this.handler.tabComplete(this.sender, "notes", new String[0]));
        assertTrue(this.sender.getMessages().isEmpty());
    }
}
