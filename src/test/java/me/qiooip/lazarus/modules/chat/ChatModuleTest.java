package me.qiooip.lazarus.modules.chat;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.chat.bukkit.ChatService;
import me.qiooip.lazarus.modules.chat.bukkit.command.LffCommandHandler;
import me.qiooip.lazarus.modules.chat.support.FakeChatBroadcasts;
import me.qiooip.lazarus.modules.chat.support.FakeChatColors;
import me.qiooip.lazarus.modules.chat.support.FakeChatCommandRegistrar;
import me.qiooip.lazarus.modules.chat.support.FakeChatFactions;
import me.qiooip.lazarus.modules.chat.support.FakeChatListenerRegistrar;
import me.qiooip.lazarus.modules.chat.support.FakeChatMessages;
import me.qiooip.lazarus.modules.chat.support.FakeChatProfiles;
import me.qiooip.lazarus.modules.chat.support.FakeChatRanks;
import me.qiooip.lazarus.modules.chat.support.FakeChatServer;
import me.qiooip.lazarus.modules.chat.support.FakeChatSettings;
import me.qiooip.lazarus.modules.chat.support.FakeChatTimers;
import me.qiooip.lazarus.modules.chat.support.TestChatPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatModuleTest {

    private FakeChatSettings settings;
    private FakeChatMessages messages;
    private FakeChatRanks ranks;
    private FakeChatColors colors;
    private FakeChatFactions factions;
    private FakeChatProfiles profiles;
    private FakeChatServer server;
    private FakeChatBroadcasts broadcasts;
    private FakeChatTimers timers;
    private FakeChatListenerRegistrar listeners;
    private FakeChatCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeChatSettings();
        this.messages = new FakeChatMessages();
        this.ranks = new FakeChatRanks();
        this.colors = new FakeChatColors();
        this.factions = new FakeChatFactions();
        this.profiles = new FakeChatProfiles();
        this.server = new FakeChatServer();
        this.broadcasts = new FakeChatBroadcasts();
        this.timers = new FakeChatTimers();
        this.listeners = new FakeChatListenerRegistrar();
        this.commands = new FakeChatCommandRegistrar();
    }

    private ChatModule newModule() {
        return new ChatModule(this.settings, this.messages, this.ranks, this.colors,
            this.factions, this.profiles, this.server, this.broadcasts, this.timers,
            this.listeners, this.commands);
    }

    private static Object moduleService(ChatModule module) {
        try {
            Field field = ChatModule.class.getDeclaredField("service");
            field.setAccessible(true);
            return field.get(module);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void nameIsChat() {
        assertEquals("chat", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndLffCommandAndDelegatesApi() {
        ChatModule module = this.newModule();
        TestChatPlayer player = new TestChatPlayer("Player");

        module.start();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.registered);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("lff", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(LffCommandHandler.class, this.commands.registrations.get(0).handler.getClass());

        this.ranks.prefix = "&c[Raw] ";
        assertEquals("&c[Raw] ", module.prefix(player.asPlayer()));
        assertEquals(Collections.singletonList("prefix"), this.ranks.calls);

        module.performLffCommand(player.asPlayer());
        assertEquals(Arrays.asList("line1 Player &c[Raw] ", "line2 Player"), this.broadcasts.messages);
        assertEquals(1, this.timers.calls);

        module.stop();
        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.unregistered);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartDoesNotUnregister() {
        ChatModule module = this.newModule();

        module.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void listenerFailureRollsBackWithoutCommand() {
        this.listeners.failOnRegisterCall = 0;
        ChatModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "lff";
        ChatModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("lff", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyChatModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        ChatModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("chat");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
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
