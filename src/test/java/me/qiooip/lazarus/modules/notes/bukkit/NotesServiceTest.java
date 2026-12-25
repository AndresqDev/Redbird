package me.qiooip.lazarus.modules.notes.bukkit;

import me.qiooip.lazarus.modules.notes.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.notes.support.FakeNotesBroadcasts;
import me.qiooip.lazarus.modules.notes.support.FakeNotesFormatter;
import me.qiooip.lazarus.modules.notes.support.FakeNotesMessages;
import me.qiooip.lazarus.modules.notes.support.TestConsoleSender;
import me.qiooip.lazarus.modules.notes.support.TestNotesPlayer;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NotesServiceTest {

    private ProfilesApi profiles;
    private FakeNotesMessages messages;
    private FakeNotesFormatter formatter;
    private FakeNotesBroadcasts broadcasts;
    private FakeListenerRegistrar listeners;
    private NotesService service;
    private TestNotesPlayer target;
    private Userdata userdata;
    private List<String> notes;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.messages = new FakeNotesMessages();
        this.formatter = new FakeNotesFormatter();
        this.broadcasts = new FakeNotesBroadcasts();
        this.listeners = new FakeListenerRegistrar();
        this.service = new NotesService(this.profiles, this.messages, this.formatter, this.broadcasts,
            this.listeners);
        this.target = new TestNotesPlayer("Target");
        this.userdata = mock(Userdata.class);
        this.notes = new ArrayList<>();
        when(this.userdata.getNotes()).thenReturn(this.notes);
        when(this.profiles.getUserdata(this.target.asPlayer())).thenReturn(this.userdata);
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnlyOnce() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        assertThrows(IllegalStateException.class, this.service::start);
        this.service.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void addNoteJoinsArgumentsFromThirdIndexAndSendsAddedMessage() {
        TestConsoleSender sender = new TestConsoleSender();

        this.service.addNote(sender, this.target.asPlayer(),
            new String[]{"add", "Target", "first", "second", "third"});

        assertEquals(Collections.singletonList("first second third"), this.notes);
        assertEquals(3, this.formatter.lastStart);
        assertEquals(" ", this.formatter.lastDelimiter);
        assertEquals(Collections.singletonList("PADDED Target"), sender.getMessages());
        assertEquals(Collections.emptyList(), this.target.messages());
    }

    @Test
    void addNoteWithShortArgsAddsEmptyNoteAndSuffixes() {
        TestConsoleSender sender = new TestConsoleSender();

        this.service.addNote(sender, this.target.asPlayer(), new String[]{"add", "Target"});
        assertEquals(Collections.singletonList(""), this.notes);
        assertEquals(3, this.formatter.lastStart);

        this.messages.prefix = "LIVE";
        this.messages.put(me.qiooip.lazarus.modules.notes.api.NotesMessage.NOTES_COMMAND_NOTE_ADDED, "A <player>");
        this.service.addNote(sender, this.target.asPlayer(), new String[]{"add", "Target", "suffix"});
        assertEquals(Arrays.asList("", "suffix"), this.notes);
        assertEquals("LIVE A Target", sender.getMessages().get(sender.getMessages().size() - 1));
    }

    @Test
    void addNoteWithNullNotesListThrowsLegacyNullPointer() {
        when(this.userdata.getNotes()).thenReturn(null);
        TestConsoleSender sender = new TestConsoleSender();

        assertThrows(NullPointerException.class,
            () -> this.service.addNote(sender, this.target.asPlayer(), new String[]{"add", "Target", "x"}));
    }

    @Test
    void removeNoteValidatesNumberEmptyAndBounds() {
        TestConsoleSender sender = new TestConsoleSender();
        this.messages.prefix = "LIVE";

        this.service.removeNote(sender, this.target.asPlayer(), "abc");
        assertEquals(Collections.singletonList("LIVEINVALID_NUMBER"), sender.getMessages());

        sender.clearMessages();
        this.service.removeNote(sender, this.target.asPlayer(), "1");
        assertEquals(Collections.singletonList("LIVENO_NOTES Target"), sender.getMessages());

        this.notes.addAll(Arrays.asList("one", "two", "three"));
        sender.clearMessages();
        this.service.removeNote(sender, this.target.asPlayer(), "0");
        assertEquals(Arrays.asList("LIVEMISSING 0"), sender.getMessages());

        sender.clearMessages();
        this.service.removeNote(sender, this.target.asPlayer(), "4");
        assertEquals(Arrays.asList("LIVEMISSING 4"), sender.getMessages());

        sender.clearMessages();
        this.service.removeNote(sender, this.target.asPlayer(), "-2");
        assertEquals(Arrays.asList("LIVEREMOVED 2"), sender.getMessages());
        assertEquals(Arrays.asList("one", "three"), this.notes);

        sender.clearMessages();
        this.service.removeNote(sender, this.target.asPlayer(), "2147483648");
        assertEquals(Arrays.asList("LIVEINVALID_NUMBER"), sender.getMessages());

        sender.clearMessages();
        assertThrows(IndexOutOfBoundsException.class,
            () -> this.service.removeNote(sender, this.target.asPlayer(), "-2147483648"));
        assertTrue(sender.getMessages().isEmpty());
        assertEquals(Arrays.asList("one", "three"), this.notes);
    }

    @Test
    void listNotesHandlesEmptyAndFormatsIndicesAndNotes() {
        TestConsoleSender sender = new TestConsoleSender();
        this.messages.prefix = "LIVE";

        this.service.listNotes(sender, this.target.asPlayer());
        assertEquals(Collections.singletonList("LIVENO_NOTES Target"), sender.getMessages());

        sender.clearMessages();
        this.notes.addAll(Arrays.asList("first note", "second note"));
        this.service.listNotes(sender, this.target.asPlayer());
        assertEquals(Arrays.asList("", "LIVENOTES Target", "F 1 first note", "F 2 second note", ""),
            sender.getMessages());
    }

    @Test
    void playerJoinBroadcastsNotesOnlyWhenPresent() {
        this.service.onPlayerJoin(new PlayerJoinEvent(this.target.asPlayer(), ""));
        assertTrue(this.broadcasts.messages.isEmpty());

        this.notes.addAll(Arrays.asList("first", "second"));
        this.service.onPlayerJoin(new PlayerJoinEvent(this.target.asPlayer(), ""));

        assertEquals(Arrays.asList("", "PNOTES Target", "F 1 first", "F 2 second", ""),
            this.broadcasts.messages);
    }
}
