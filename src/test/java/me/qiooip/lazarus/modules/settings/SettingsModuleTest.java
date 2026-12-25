package me.qiooip.lazarus.modules.settings;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.settings.api.SettingsApi;
import me.qiooip.lazarus.modules.settings.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.settings.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.settings.support.FakeSettingsConfig;
import me.qiooip.lazarus.modules.settings.support.FakeSettingsInventories;
import me.qiooip.lazarus.modules.settings.support.FakeSettingsMessages;
import me.qiooip.lazarus.modules.settings.support.FakeSettingsServer;
import me.qiooip.lazarus.modules.settings.support.TestSettingsPlayer;
import me.qiooip.lazarus.modules.settings.support.TestSettingsProfile;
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SettingsModuleTest {

    private ProfilesApi profiles;
    private FakeSettingsConfig config;
    private FakeSettingsMessages messages;
    private FakeSettingsInventories inventories;
    private FakeSettingsServer server;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;
    private Map<UUID, Userdata> userdata;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.userdata = new HashMap<>();
        when(this.profiles.getUserdata(any(Player.class))).thenAnswer(invocation ->
            this.userdata.get(((Player) invocation.getArgument(0)).getUniqueId()));
        this.config = new FakeSettingsConfig();
        this.messages = new FakeSettingsMessages();
        this.inventories = new FakeSettingsInventories();
        this.server = new FakeSettingsServer();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private SettingsModule newModule() {
        return new SettingsModule(this.profiles, this.config, this.messages, this.inventories,
            this.server, this.listeners, this.commands);
    }

    @Test
    void nameIsSettings() {
        assertEquals("settings", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndCommandsAndDelegatesApi() {
        TestSettingsPlayer player = new TestSettingsPlayer("Player");
        TestSettingsProfile profile = new TestSettingsProfile();
        this.userdata.put(player.getUniqueId(), profile.asUserdata());
        this.server.onlinePlayers.add(player.asPlayer());
        SettingsModule module = this.newModule();

        module.start();

        assertEquals(1, this.listeners.registered.size());
        assertEquals(7, this.commands.registrations.size());
        assertEquals("settings", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals("togglechat", this.commands.registrations.get(1).name);
        assertEquals(Collections.singletonList("tchat"), this.commands.registrations.get(1).aliases);
        assertEquals("togglecobble", this.commands.registrations.get(2).name);
        assertEquals(Arrays.asList("tcobble", "cobble"), this.commands.registrations.get(2).aliases);
        assertEquals("toggledeathmessages", this.commands.registrations.get(3).name);
        assertEquals(Collections.singletonList("tdeathmessages"), this.commands.registrations.get(3).aliases);
        assertEquals("togglefoundore", this.commands.registrations.get(4).name);
        assertEquals(Collections.singletonList("tfoundore"), this.commands.registrations.get(4).aliases);
        assertEquals("togglelightning", this.commands.registrations.get(5).name);
        assertEquals(Collections.singletonList("tlightning"), this.commands.registrations.get(5).aliases);
        assertEquals("togglescoreboard", this.commands.registrations.get(6).name);
        assertEquals(Arrays.asList("togglesb", "tscoreboard"), this.commands.registrations.get(6).aliases);

        module.togglePublicChat(player.asPlayer());
        assertFalse(profile.settings.isPublicChat());
        module.toggleCobble(player.asPlayer());
        assertFalse(profile.settings.isCobble());
        module.toggleDeathMessages(player.asPlayer());
        assertFalse(profile.settings.isDeathMessages());
        module.toggleFoundOre(player.asPlayer());
        assertFalse(profile.settings.isFoundOre());
        module.toggleLightning(player.asPlayer());
        assertFalse(profile.settings.isLightning());
        module.toggleScoreboard(player.asPlayer());
        assertFalse(profile.settings.isScoreboard());
        assertSame(this.inventories.created.get(0).inventory,
            module.getSettingsInventory(player.asPlayer()));
        module.stop();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.unregistered);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    private static Object moduleService(SettingsModule module) {
        try {
            Field field = SettingsModule.class.getDeclaredField("service");
            field.setAccessible(true);
            return field.get(module);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregister() {
        SettingsModule module = this.newModule();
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
        SettingsModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "togglecobble";
        SettingsModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(3, this.commands.registrations.size());
        assertEquals("togglecobble", this.commands.registrations.get(2).name);
    }

    @Test
    void namedCoreStopStopsOnlySettingsModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        SettingsModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("settings");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresSettingsApiAndModuleAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int handlerManager = fieldNames.indexOf("handlerManager");
        int settingsApi = fieldNames.indexOf("settingsHandler");
        int settingsModule = fieldNames.indexOf("settingsModule");

        assertTrue(handlerManager >= 0);
        assertTrue(settingsApi > handlerManager);
        assertTrue(settingsModule > settingsApi);
        assertEquals(SettingsApi.class, Lazarus.class.getDeclaredField("settingsHandler").getType());
        assertEquals(SettingsModule.class, Lazarus.class.getDeclaredField("settingsModule").getType());
        assertEquals(SettingsApi.class, Lazarus.class.getMethod("getSettingsHandler").getReturnType());
        assertEquals(SettingsModule.class, Lazarus.class.getMethod("getSettingsModule").getReturnType());
        String[] removed = {"me.qiooip.lazarus.handlers.settings.SettingsHandler",
            "me.qiooip.lazarus.commands.SettingsCommand",
            "me.qiooip.lazarus.commands.ToggleChatCommand",
            "me.qiooip.lazarus.commands.ToggleCobbleCommand",
            "me.qiooip.lazarus.commands.ToggleDeathMessagesCommand",
            "me.qiooip.lazarus.commands.ToggleFoundOreCommand",
            "me.qiooip.lazarus.commands.ToggleLightningCommand",
            "me.qiooip.lazarus.commands.ToggleScoreboardCommand"};
        for(String name : removed) {
            assertThrows(ClassNotFoundException.class, () -> Class.forName(name));
        }
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.settings.api.SettingsApi", false, loader));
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
