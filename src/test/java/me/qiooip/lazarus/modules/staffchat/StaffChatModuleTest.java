package me.qiooip.lazarus.modules.staffchat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatApi;
import me.qiooip.lazarus.modules.staffchat.bukkit.StaffChatService;
import me.qiooip.lazarus.modules.staffchat.bukkit.command.StaffChatCommandHandler;
import me.qiooip.lazarus.modules.staffchat.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.staffchat.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.staffchat.support.FakeStaffChatBroadcasts;
import me.qiooip.lazarus.modules.staffchat.support.FakeStaffChatFormatter;
import me.qiooip.lazarus.modules.staffchat.support.FakeStaffChatMessages;
import me.qiooip.lazarus.modules.staffchat.support.TestStaffChatPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaffChatModuleTest {

    private FakeStaffChatMessages messages;
    private FakeStaffChatBroadcasts broadcasts;
    private FakeStaffChatFormatter formatter;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.messages = new FakeStaffChatMessages();
        this.broadcasts = new FakeStaffChatBroadcasts();
        this.formatter = new FakeStaffChatFormatter();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private StaffChatModule newModule() {
        return new StaffChatModule(this.messages, this.broadcasts, this.formatter, this.listeners,
            this.commands);
    }

    @Test
    void nameIsStaffChat() {
        assertEquals("staffchat", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndCommandAndDelegatesApi() {
        StaffChatModule module = this.newModule();
        TestStaffChatPlayer player = new TestStaffChatPlayer("Player");

        module.start();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.registered);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("staffchat", this.commands.registrations.get(0).name);
        assertEquals(Arrays.asList("sc", "staffc", "schat"), this.commands.registrations.get(0).aliases);
        assertEquals(StaffChatCommandHandler.class, this.commands.registrations.get(0).handler.getClass());

        module.toggleStaffChat(player.asPlayer());
        assertTrue(module.isStaffChatEnabled(player.asPlayer()));
        assertEquals(Collections.singletonList("PENABLED"), player.messages());
        module.sendStaffChat(player.asPlayer(), "message");
        assertEquals(Collections.singletonList("F Player message"), this.broadcasts.messages);
        module.toggleStaffChat(player.asPlayer());
        assertFalse(module.isStaffChatEnabled(player.asPlayer()));
        module.stop();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.unregistered);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    private static Object moduleService(StaffChatModule module) {
        try {
            Field field = StaffChatModule.class.getDeclaredField("service");
            field.setAccessible(true);
            return field.get(module);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregister() {
        StaffChatModule module = this.newModule();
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
        StaffChatModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "staffchat";
        StaffChatModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("staffchat", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyStaffChatModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        StaffChatModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("staffchat");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresStaffChatApiAndModuleAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int handlerManager = fieldNames.indexOf("handlerManager");
        int staffChatApi = fieldNames.indexOf("staffChatHandler");
        int staffChatModule = fieldNames.indexOf("staffChatModule");

        assertTrue(handlerManager >= 0);
        assertTrue(staffChatApi > handlerManager);
        assertTrue(staffChatModule > staffChatApi);
        assertEquals(StaffChatApi.class, Lazarus.class.getDeclaredField("staffChatHandler").getType());
        assertEquals(StaffChatModule.class, Lazarus.class.getDeclaredField("staffChatModule").getType());
        assertEquals(StaffChatApi.class, Lazarus.class.getMethod("getStaffChatHandler").getReturnType());
        assertEquals(StaffChatModule.class, Lazarus.class.getMethod("getStaffChatModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.staff.StaffChatHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.StaffChatCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.staffchat.api.StaffChatApi", false, loader));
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
