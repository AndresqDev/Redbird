package me.qiooip.lazarus.modules.notes;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.notes.api.NotesApi;
import me.qiooip.lazarus.modules.notes.bukkit.NotesService;
import me.qiooip.lazarus.modules.notes.bukkit.command.NotesCommandHandler;
import me.qiooip.lazarus.modules.notes.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.notes.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.notes.support.FakeNotesBroadcasts;
import me.qiooip.lazarus.modules.notes.support.FakeNotesFormatter;
import me.qiooip.lazarus.modules.notes.support.FakeNotesMessages;
import me.qiooip.lazarus.modules.notes.support.TestConsoleSender;
import me.qiooip.lazarus.modules.notes.support.TestNotesPlayer;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NotesModuleTest {

    private ProfilesApi profiles;
    private FakeNotesMessages messages;
    private FakeNotesFormatter formatter;
    private FakeNotesBroadcasts broadcasts;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.messages = new FakeNotesMessages();
        this.formatter = new FakeNotesFormatter();
        this.broadcasts = new FakeNotesBroadcasts();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private NotesModule newModule() {
        return new NotesModule(this.profiles, this.messages, this.formatter, this.broadcasts, this.listeners,
            this.commands);
    }

    @Test
    void nameIsNotes() {
        assertEquals("notes", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndCommandAndStopUnregisters() {
        NotesModule module = this.newModule();

        module.start();

        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof NotesService);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("notes", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(NotesCommandHandler.class, this.commands.registrations.get(0).handler.getClass());

        TestNotesPlayer target = new TestNotesPlayer("Target");
        Userdata data = mock(Userdata.class);
        when(data.getNotes()).thenReturn(new ArrayList<>());
        when(this.profiles.getUserdata(target.asPlayer())).thenReturn(data);
        TestConsoleSender sender = new TestConsoleSender();
        module.listNotes(sender, target.asPlayer());
        assertEquals(Collections.singletonList("PNO_NOTES Target"), sender.getMessages());

        module.stop();

        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartDoesNotUnregister() {
        NotesModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        module.start();
        module.stop();
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void listenerFailureRollsBackWithoutCommand() {
        this.listeners.failOnRegisterCall = 0;
        NotesModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "notes";
        NotesModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("notes", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyNotesModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        NotesModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("notes");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresNotesApiAndModuleAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int handlerManager = fieldNames.indexOf("handlerManager");
        int notesApi = fieldNames.indexOf("notesHandler");
        int notesModule = fieldNames.indexOf("notesModule");

        assertTrue(handlerManager >= 0);
        assertTrue(notesApi > handlerManager);
        assertTrue(notesModule > notesApi);
        assertEquals(NotesApi.class, Lazarus.class.getDeclaredField("notesHandler").getType());
        assertEquals(NotesModule.class, Lazarus.class.getDeclaredField("notesModule").getType());
        assertEquals(NotesApi.class, Lazarus.class.getMethod("getNotesHandler").getReturnType());
        assertEquals(NotesModule.class, Lazarus.class.getMethod("getNotesModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.staff.NotesHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.NotesCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.notes.api.NotesApi", false, loader));
    }

    private static final class TraceModule implements Module {

        private final String name;
        private final List<String> stops;

        private TraceModule(String name, List<String> stops) {
            this.name = name;
            this.stops = stops;
        }

        @Override
        public String name() {
            return this.name;
        }

        @Override
        public void start() {
            this.stops.add("start:" + this.name);
        }

        @Override
        public void stop() {
            this.stops.add("stop:" + this.name);
        }
    }
}
