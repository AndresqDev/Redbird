package me.qiooip.lazarus.modules.kits;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.modules.factions.api.TerritoryQuery;
import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.api.KitSettings;
import me.qiooip.lazarus.modules.kits.storage.KitItemCodec;
import me.qiooip.lazarus.modules.kits.storage.KitRecord;
import me.qiooip.lazarus.modules.kits.storage.KitRepository;
import me.qiooip.lazarus.modules.kits.support.TestConsoleSender;
import me.qiooip.lazarus.modules.profiles.api.PlayerKitDelays;
import me.qiooip.lazarus.modules.staff.api.StaffModeQuery;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitsModuleTest {

    @Test
    void startLoadsKitsSnapshotsOverridesRegistersListenerAndCommandAndStopSaves() {
        FakeRepository repository = new FakeRepository(Arrays.asList(
            new KitRecord("Starter", "NORMAL", 0, "c1", "a1"),
            new KitRecord("King", "SPECIAL", -1, "c2", "a2")));
        FakeSettings settings = new FakeSettings();
        settings.overrides.put("archer", Collections.singletonList("&7line"));
        FakeListenerRegistrar listeners = new FakeListenerRegistrar();
        FakeCommandRegistrar commands = new FakeCommandRegistrar();
        StubMessages messages = new StubMessages();

        KitsModule module = new KitsModule(null, repository, new FakeCodec(), messages, settings,
            new FakeDelays(), new FakeTerritory(), new FakeStaffMode(), listeners, commands);

        module.start();

        assertEquals("kits", module.name());
        assertEquals(1, repository.loadCalls);
        assertEquals(1, settings.overridesCalls);
        assertEquals(1, listeners.registered.size());
        assertEquals("kit", commands.name);
        assertEquals(Collections.singletonList("kits"), commands.aliases);
        assertNotNull(commands.handler);
        assertTrue(commands.handler instanceof me.qiooip.lazarus.modules.kits.bukkit.command.KitCommandExecutor);

        TestConsoleSender sender = new TestConsoleSender("lazarus.kits.delay");
        assertTrue(commands.handler.execute(sender, "kit", new String[] {"delay", "Starter", "60"}));
        assertEquals(Collections.singletonList("PStarter:"
            + DurationFormatUtils.formatDurationWords(60000L, true, true)), sender.getMessages());

        module.stop();

        assertEquals(1, listeners.unregistered.size());
        assertSame(listeners.registered.get(0), listeners.unregistered.get(0));
        assertTrue(repository.saveCalled);
        assertEquals(2, repository.saved.size());
        assertEquals("Starter", repository.saved.get(0).getName());
        assertEquals(60, repository.saved.get(0).getDelay());
        assertEquals("King", repository.saved.get(1).getName());
        assertTrue(commands.handler.tabComplete(sender, "kit", new String[] {""}).isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackListenerThroughCoreWithoutSaving() {
        FakeRepository repository = new FakeRepository(Collections.singletonList(
            new KitRecord("Starter", "NORMAL", 0, "c1", "a1")));
        FakeSettings settings = new FakeSettings();
        FakeListenerRegistrar listeners = new FakeListenerRegistrar();
        FakeCommandRegistrar commands = new FakeCommandRegistrar();
        commands.failOnRegister = true;

        KitsModule module = new KitsModule(null, repository, new FakeCodec(), new StubMessages(), settings,
            new FakeDelays(), new FakeTerritory(), new FakeStaffMode(), listeners, commands);
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, listeners.registered.size());
        assertEquals(1, listeners.unregistered.size());
        assertSame(listeners.registered.get(0), listeners.unregistered.get(0));
        assertFalse(repository.saveCalled);
        assertTrue(repository.saved.isEmpty());
        assertNotNull(commands.handler);
        assertTrue(commands.handler.tabComplete(new TestConsoleSender(), "kit", new String[] {""}).isEmpty());
    }

    @Test
    void kitDecodeFailureDuringStartRegistersNothingAndDoesNotSave() {
        FakeRepository repository = new FakeRepository(Arrays.asList(
            new KitRecord("Starter", "NORMAL", 0, "c1", "a1"),
            new KitRecord("Broken", "KITMAP", 0, "c2", "a2")));
        FakeCodec codec = new FakeCodec();
        codec.failOnCall = 2;
        FakeSettings settings = new FakeSettings();
        FakeListenerRegistrar listeners = new FakeListenerRegistrar();
        FakeCommandRegistrar commands = new FakeCommandRegistrar();

        KitsModule module = new KitsModule(null, repository, codec, new StubMessages(), settings,
            new FakeDelays(), new FakeTerritory(), new FakeStaffMode(), listeners, commands);
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, repository.loadCalls);
        assertEquals(1, settings.overridesCalls);
        assertTrue(listeners.registered.isEmpty());
        assertTrue(listeners.unregistered.isEmpty());
        assertNull(commands.handler);
        assertFalse(repository.saveCalled);
    }

    @Test
    void applyKitForMissingKitFailsLikeLegacyLookup() {
        FakeRepository repository = new FakeRepository(Collections.emptyList());
        FakeListenerRegistrar listeners = new FakeListenerRegistrar();
        FakeCommandRegistrar commands = new FakeCommandRegistrar();
        KitsModule module = new KitsModule(null, repository, new FakeCodec(), new StubMessages(), new FakeSettings(),
            new FakeDelays(), new FakeTerritory(), new FakeStaffMode(), listeners, commands);
        module.start();

        assertThrows(NullPointerException.class, () -> module.applyKit(null, "King"));

        module.stop();
    }

    private static final class FakeRepository implements KitRepository {

        private final List<KitRecord> records;
        private final List<KitRecord> saved = new ArrayList<>();
        private final List<String> removed = new ArrayList<>();
        private int loadCalls;
        private boolean saveCalled;

        private FakeRepository(List<KitRecord> records) {
            this.records = records;
        }

        @Override
        public List<KitRecord> load() {
            this.loadCalls++;
            return new ArrayList<>(this.records);
        }

        @Override
        public void saveAll(List<KitRecord> kits) {
            this.saveCalled = true;
            this.saved.clear();
            this.saved.addAll(kits);
        }

        @Override
        public void remove(String name) {
            this.removed.add(name);
        }
    }

    private static final class FakeCodec implements KitItemCodec {

        private int failOnCall;
        private int calls;

        @Override
        public String toBase64(ItemStack[] items) {
            return "enc:" + (items == null ? "null" : items.length);
        }

        @Override
        public ItemStack[] fromBase64(String data) {
            this.calls++;
            if (this.failOnCall > 0 && this.calls == this.failOnCall) {
                throw new IllegalStateException("decode failed");
            }
            return new ItemStack[data == null ? 0 : data.length()];
        }
    }

    private static final class FakeSettings implements KitSettings {

        private final Map<String, List<String>> overrides = new HashMap<>();
        private int overridesCalls;

        @Override
        public boolean kitmapModeEnabled() {
            return false;
        }

        @Override
        public boolean firstJoinKitEnabled() {
            return false;
        }

        @Override
        public String firstJoinKit() {
            return "Starter";
        }

        @Override
        public List<String> kitSignFormat() {
            return Arrays.asList("", "&a[Kit]", "&7<kitName>", "");
        }

        @Override
        public Map<String, List<String>> kitSignFormatOverrides() {
            this.overridesCalls++;
            return this.overrides;
        }
    }

    private static final class StubMessages implements KitMessages {

        private final Map<KitMessage, String> messages = new EnumMap<>(KitMessage.class);

        private StubMessages() {
            this.messages.put(KitMessage.SET_DELAY_CHANGED, "<kit>:<delay>");
            this.messages.put(KitMessage.COMMANDS_INVALID_DURATION, "invalid");
            this.messages.put(KitMessage.SET_DELAY_USAGE, "usage");
            this.messages.put(KitMessage.DOESNT_EXISTS, "missing <kit>");
        }

        @Override
        public String kitPrefix() {
            return "P";
        }

        @Override
        public String prefix() {
            return "";
        }

        @Override
        public List<String> playerUsage() {
            return Collections.emptyList();
        }

        @Override
        public List<String> adminUsage() {
            return Collections.emptyList();
        }

        @Override
        public String message(KitMessage message) {
            String value = this.messages.get(message);
            return value != null ? value : message.name();
        }
    }

    private static final class FakeDelays implements PlayerKitDelays {

        @Override
        public boolean contains(UUID playerId, String kitName) {
            return false;
        }

        @Override
        public Long get(UUID playerId, String kitName) {
            return null;
        }

        @Override
        public void put(UUID playerId, String kitName, long availableAt) {
        }
    }

    private static final class FakeTerritory implements TerritoryQuery {

        @Override
        public boolean isSafeZone(Player player) {
            return false;
        }
    }

    private static final class FakeStaffMode implements StaffModeQuery {

        @Override
        public boolean isInStaffMode(Player player) {
            return false;
        }
    }

    private static final class FakeListenerRegistrar implements ListenerRegistrar {

        private final List<Listener> registered = new ArrayList<>();
        private final List<Listener> unregistered = new ArrayList<>();

        @Override
        public void register(Listener listener) {
            this.registered.add(listener);
        }

        @Override
        public void unregister(Listener listener) {
            this.unregistered.add(listener);
        }
    }

    private static final class FakeCommandRegistrar implements CommandRegistrar {

        private String name;
        private List<String> aliases;
        private CommandHandler handler;
        private boolean failOnRegister;

        @Override
        public void register(String name, List<String> aliases, CommandHandler handler) {
            this.name = name;
            this.aliases = aliases;
            this.handler = handler;
            if (this.failOnRegister) {
                throw new IllegalStateException("register failed");
            }
        }
    }
}
