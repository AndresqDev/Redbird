package me.qiooip.lazarus.modules.chatcontrol;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi;
import me.qiooip.lazarus.modules.chatcontrol.bukkit.ChatControlService;
import me.qiooip.lazarus.modules.chatcontrol.bukkit.command.ChatControlCommandHandler;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlBroadcasts;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlCooldowns;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlFormatter;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlMessages;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlServer;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlSettings;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeListenerRegistrar;
import org.bukkit.command.CommandSender;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChatControlModuleTest {

    private FakeChatControlSettings settings;
    private FakeChatControlMessages messages;
    private FakeChatControlFormatter formatter;
    private FakeChatControlBroadcasts broadcasts;
    private FakeChatControlServer server;
    private FakeChatControlCooldowns cooldowns;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeChatControlSettings();
        this.messages = new FakeChatControlMessages();
        this.formatter = new FakeChatControlFormatter();
        this.broadcasts = new FakeChatControlBroadcasts();
        this.server = new FakeChatControlServer();
        this.cooldowns = new FakeChatControlCooldowns();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private ChatControlModule newModule() {
        return new ChatControlModule(this.settings, this.messages, this.formatter, this.broadcasts,
            this.server, this.cooldowns, this.listeners, this.commands);
    }

    @Test
    void nameIsChatControl() {
        assertEquals("chatcontrol", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndCommandAndDelegatesApi() {
        ChatControlModule module = this.newModule();
        CommandSender sender = mock(CommandSender.class);
        when(sender.getName()).thenReturn("Admin");

        module.start();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.registered);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("chat", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(ChatControlCommandHandler.class, this.commands.registrations.get(0).handler.getClass());

        module.toggleChat(sender);
        assertEquals("PMUTED Admin", this.broadcasts.messages.get(0));
        module.toggleChat(sender);
        assertEquals("PUNMUTED Admin", this.broadcasts.messages.get(1));
        this.formatter.parseResult = -1;
        module.setDelay(sender, "bad");
        assertEquals(Collections.singletonList("bad"), this.formatter.parsed);
        module.toggleFoundOreMessages(sender);
        assertFalse(module.isShowFoundOre());
        module.toggleFoundOreMessages(sender);
        assertTrue(module.isShowFoundOre());
        module.clearChat(sender);
        assertEquals("PCLEAR Admin", this.broadcasts.messages.get(2));
        module.stop();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.unregistered);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    private static Object moduleService(ChatControlModule module) {
        try {
            Field field = ChatControlModule.class.getDeclaredField("service");
            field.setAccessible(true);
            return field.get(module);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregister() {
        ChatControlModule module = this.newModule();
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
        ChatControlModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "chat";
        ChatControlModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("chat", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyChatControlModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        ChatControlModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("chatcontrol");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresChatControlBeforeHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int chatControlModule = fieldNames.indexOf("chatControlModule");
        int chatControlApi = fieldNames.indexOf("chatControlHandler");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(chatControlApi >= 0);
        assertTrue(chatControlModule > chatControlApi);
        assertTrue(handlerManager > chatControlModule);
        assertEquals(ChatControlApi.class, Lazarus.class.getDeclaredField("chatControlHandler").getType());
        assertEquals(ChatControlModule.class, Lazarus.class.getDeclaredField("chatControlModule").getType());
        assertEquals(ChatControlApi.class, Lazarus.class.getMethod("getChatControlHandler").getReturnType());
        assertEquals(ChatControlModule.class, Lazarus.class.getMethod("getChatControlModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.chat.ChatControlHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.ChatControlCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.block.FoundOreHandler", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi", false, loader));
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
