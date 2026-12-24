package me.qiooip.lazarus.modules.kits.bukkit;

import me.qiooip.lazarus.modules.factions.api.TerritoryQuery;
import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.api.KitSettings;
import me.qiooip.lazarus.modules.kits.domain.KitType;
import me.qiooip.lazarus.modules.kits.storage.KitItemCodec;
import me.qiooip.lazarus.modules.kits.storage.YamlKitRepository;
import me.qiooip.lazarus.modules.kits.support.TestConsoleSender;
import me.qiooip.lazarus.modules.profiles.api.PlayerKitDelays;
import me.qiooip.lazarus.modules.staff.api.StaffModeQuery;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitsServiceTest {

    @Test
    void removeKitSavesLoadedConfigImmediatelyAndNewKitsOnlyOnFullSave(@TempDir File directory) throws IOException {
        File file = new File(directory, "kits.yml");
        String yaml = "Existing:\n"
            + "  type: NORMAL\n"
            + "  delay: 0\n"
            + "  contents: \"c\"\n"
            + "  armor: \"a\"\n";
        Files.write(file.toPath(), yaml.getBytes(StandardCharsets.UTF_8));

        YamlKitRepository repository = new YamlKitRepository(file, () -> null);
        StubMessages messages = new StubMessages();
        KitsService service = new KitsService(null, repository, new LengthCodec(), messages,
            new StubSettings(), new NoDelays(), new NoTerritory(), new NoStaffMode());

        service.loadKitFormats();
        service.loadKits();
        assertNotNull(service.getKit("Existing"));

        service.createKit("New", KitType.NORMAL, 5);
        service.removeKit(service.getKit("Existing"));

        YamlConfiguration afterRemove = load(file);
        assertFalse(afterRemove.contains("Existing"));
        assertFalse(afterRemove.contains("New"));
        assertNull(service.getKit("Existing"));

        service.saveKits();

        YamlConfiguration afterSave = load(file);
        assertTrue(afterSave.contains("New"));
        assertEquals("NORMAL", afterSave.getString("New.type"));
        assertEquals(5, afterSave.getInt("New.delay"));
        assertEquals("enc:36", afterSave.getString("New.contents"));
        assertEquals("enc:4", afterSave.getString("New.armor"));
    }

    @Test
    void listKitsRejectsNonPlayersUsingLiveMessages(@TempDir File directory) {
        File file = new File(directory, "kits.yml");
        YamlKitRepository repository = new YamlKitRepository(file, () -> null);
        StubMessages messages = new StubMessages();
        messages.kitPrefix = "P";
        messages.put(KitMessage.COMMANDS_FOR_PLAYERS_ONLY, "players-only");
        KitsService service = new KitsService(null, repository, new LengthCodec(), messages,
            new StubSettings(), new NoDelays(), new NoTerritory(), new NoStaffMode());

        TestConsoleSender sender = new TestConsoleSender();
        service.listKits(sender);
        assertEquals(Collections.singletonList("Pplayers-only"), sender.getMessages());

        sender.clearMessages();
        messages.kitPrefix = "Q";
        service.listKits(sender);
        assertEquals(Collections.singletonList("Qplayers-only"), sender.getMessages());
    }

    private static YamlConfiguration load(File file) {
        YamlConfiguration configuration = new YamlConfiguration();
        try {
            configuration.load(file);
        } catch (Exception error) {
            throw new AssertionError(error);
        }
        return configuration;
    }

    private static final class LengthCodec implements KitItemCodec {

        @Override
        public String toBase64(ItemStack[] items) {
            return "enc:" + (items == null ? "null" : items.length);
        }

        @Override
        public ItemStack[] fromBase64(String data) {
            return new ItemStack[data == null ? 0 : data.length()];
        }
    }

    private static final class StubMessages implements KitMessages {

        private String kitPrefix = "";
        private final Map<KitMessage, String> messages = new EnumMap<>(KitMessage.class);

        private void put(KitMessage message, String value) {
            this.messages.put(message, value);
        }

        @Override
        public String kitPrefix() {
            return this.kitPrefix;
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

    private static final class StubSettings implements KitSettings {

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
            return Collections.emptyMap();
        }
    }

    private static final class NoDelays implements PlayerKitDelays {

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

    private static final class NoTerritory implements TerritoryQuery {

        @Override
        public boolean isSafeZone(Player player) {
            return false;
        }
    }

    private static final class NoStaffMode implements StaffModeQuery {

        @Override
        public boolean isInStaffMode(Player player) {
            return false;
        }
    }
}
