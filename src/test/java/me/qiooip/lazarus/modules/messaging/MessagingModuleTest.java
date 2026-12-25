package me.qiooip.lazarus.modules.messaging;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.messaging.api.MessagingApi;
import me.qiooip.lazarus.modules.messaging.bukkit.MessagingService;
import me.qiooip.lazarus.modules.messaging.bukkit.command.MessageCommandHandler;
import me.qiooip.lazarus.modules.messaging.bukkit.command.ReplyCommandHandler;
import me.qiooip.lazarus.modules.messaging.bukkit.command.SocialSpyCommandHandler;
import me.qiooip.lazarus.modules.messaging.bukkit.command.ToggleMessagesCommandHandler;
import me.qiooip.lazarus.modules.messaging.bukkit.command.ToggleSoundsCommandHandler;
import me.qiooip.lazarus.modules.messaging.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.messaging.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingFormatter;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingMessages;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingPrefix;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingServer;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingVanish;
import me.qiooip.lazarus.modules.messaging.support.TestMessagingPlayer;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MessagingModuleTest {

    private ProfilesApi profiles;
    private FakeMessagingMessages messages;
    private FakeMessagingPrefix prefix;
    private FakeMessagingFormatter formatter;
    private FakeMessagingServer server;
    private FakeMessagingVanish vanish;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;
    private Map<UUID, Userdata> userdata;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.userdata = new HashMap<>();
        when(this.profiles.getUserdata(any(Player.class))).thenAnswer(invocation ->
            this.userdata.get(((Player) invocation.getArgument(0)).getUniqueId()));
        this.messages = new FakeMessagingMessages();
        this.prefix = new FakeMessagingPrefix();
        this.formatter = new FakeMessagingFormatter();
        this.server = new FakeMessagingServer();
        this.vanish = new FakeMessagingVanish();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private MessagingModule newModule() {
        return new MessagingModule(this.profiles, this.messages, this.prefix, this.formatter,
            this.server, this.vanish, this.listeners, this.commands);
    }

    @Test
    void nameIsMessaging() {
        assertEquals("messaging", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndCommandsAndDelegatesApi() {
        MessagingModule module = this.newModule();
        TestMessagingPlayer sender = new TestMessagingPlayer("Player");
        TestMessagingPlayer target = new TestMessagingPlayer("Target");
        me.qiooip.lazarus.modules.messaging.support.TestMessagingProfile senderProfile =
            new me.qiooip.lazarus.modules.messaging.support.TestMessagingProfile();
        me.qiooip.lazarus.modules.messaging.support.TestMessagingProfile targetProfile =
            new me.qiooip.lazarus.modules.messaging.support.TestMessagingProfile();
        this.userdata.put(sender.getUniqueId(), senderProfile.asUserdata());
        this.userdata.put(target.getUniqueId(), targetProfile.asUserdata());
        this.server.playersByUuid.put(sender.getUniqueId(), sender.asPlayer());
        this.server.playersByUuid.put(target.getUniqueId(), target.asPlayer());

        module.start();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.registered);
        assertEquals(5, this.commands.registrations.size());
        assertEquals("message", this.commands.registrations.get(0).name);
        assertEquals(Arrays.asList("msg", "m", "tell"), this.commands.registrations.get(0).aliases);
        assertEquals(MessageCommandHandler.class, this.commands.registrations.get(0).handler.getClass());
        assertEquals("reply", this.commands.registrations.get(1).name);
        assertEquals(Collections.singletonList("r"), this.commands.registrations.get(1).aliases);
        assertEquals(ReplyCommandHandler.class, this.commands.registrations.get(1).handler.getClass());
        assertEquals("socialspy", this.commands.registrations.get(2).name);
        assertEquals(Collections.singletonList("chatspy"), this.commands.registrations.get(2).aliases);
        assertEquals(SocialSpyCommandHandler.class, this.commands.registrations.get(2).handler.getClass());
        assertEquals("togglemessages", this.commands.registrations.get(3).name);
        assertEquals(Arrays.asList("togglemsg", "tmsg", "togglepm", "tpm"),
            this.commands.registrations.get(3).aliases);
        assertEquals(ToggleMessagesCommandHandler.class, this.commands.registrations.get(3).handler.getClass());
        assertEquals("togglesounds", this.commands.registrations.get(4).name);
        assertEquals(Collections.singletonList("tsounds"), this.commands.registrations.get(4).aliases);
        assertEquals(ToggleSoundsCommandHandler.class, this.commands.registrations.get(4).handler.getClass());

        module.sendMessage(sender.asPlayer(), target.asPlayer(), "hello");
        assertEquals("TO R:Target: hello", sender.messages().get(0));
        module.toggleSocialSpy(target.asPlayer());
        assertTrue(module.isSocialSpying(target.asPlayer()));
        module.toggleSocialSpy(target.asPlayer());
        assertFalse(module.isSocialSpying(target.asPlayer()));
        module.toggleMessages(sender.asPlayer());
        assertFalse(senderProfile.settings.isMessages());
        module.toggleSounds(sender.asPlayer());
        assertFalse(senderProfile.settings.isSounds());
        module.stop();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.unregistered);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    private static Object moduleService(MessagingModule module) {
        try {
            Field field = MessagingModule.class.getDeclaredField("service");
            field.setAccessible(true);
            return field.get(module);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregister() {
        MessagingModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        module.start();
        module.stop();
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void listenerFailureRollsBackWithoutCommands() {
        this.listeners.failOnRegisterCall = 0;
        MessagingModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "reply";
        MessagingModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(2, this.commands.registrations.size());
        assertEquals("reply", this.commands.registrations.get(1).name);
    }

    @Test
    void namedCoreStopStopsOnlyMessagingModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        MessagingModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("messaging");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresMessagingApiAndModuleAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int handlerManager = fieldNames.indexOf("handlerManager");
        int messagingApi = fieldNames.indexOf("messagingHandler");
        int messagingModule = fieldNames.indexOf("messagingModule");

        assertTrue(handlerManager >= 0);
        assertTrue(messagingApi > handlerManager);
        assertTrue(messagingModule > messagingApi);
        assertEquals(MessagingApi.class, Lazarus.class.getDeclaredField("messagingHandler").getType());
        assertEquals(MessagingModule.class, Lazarus.class.getDeclaredField("messagingModule").getType());
        assertEquals(MessagingApi.class, Lazarus.class.getMethod("getMessagingHandler").getReturnType());
        assertEquals(MessagingModule.class, Lazarus.class.getMethod("getMessagingModule").getReturnType());
        String[] removed = {"me.qiooip.lazarus.handlers.chat.MessagingHandler",
            "me.qiooip.lazarus.commands.base.MessageCommand",
            "me.qiooip.lazarus.commands.base.ReplyCommand",
            "me.qiooip.lazarus.commands.base.SocialSpyCommand",
            "me.qiooip.lazarus.commands.base.ToggleMsgCommand",
            "me.qiooip.lazarus.commands.base.ToggleSoundsCommand"};
        for(String name : removed) {
            assertThrows(ClassNotFoundException.class, () -> Class.forName(name));
        }
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.messaging.api.MessagingApi", false, loader));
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
