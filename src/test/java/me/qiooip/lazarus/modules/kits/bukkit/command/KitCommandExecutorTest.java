package me.qiooip.lazarus.modules.kits.bukkit.command;

import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.bukkit.KitData;
import me.qiooip.lazarus.modules.kits.domain.KitType;
import me.qiooip.lazarus.modules.kits.support.TestConsoleSender;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitCommandExecutorTest {

    @Test
    void noArgumentsShowsAdminUsageSnapshotAndLivePlayerUsage() {
        FakeMessages messages = new FakeMessages();
        messages.adminUsage = new ArrayList<>(Collections.singletonList("old-admin"));
        messages.playerUsage = new ArrayList<>(Collections.singletonList("old-player"));

        KitCommandExecutor executor = new KitCommandExecutor(new FakeTarget(), messages);
        messages.adminUsage = new ArrayList<>(Collections.singletonList("new-admin"));
        messages.playerUsage = new ArrayList<>(Collections.singletonList("new-player"));

        TestConsoleSender admin = new TestConsoleSender("lazarus.kits.admin");
        assertTrue(executor.execute(admin, "kit", new String[0]));
        assertEquals(Collections.singletonList("old-admin"), admin.getMessages());

        TestConsoleSender player = new TestConsoleSender();
        assertTrue(executor.execute(player, "kit", new String[0]));
        assertEquals(Collections.singletonList("new-player"), player.getMessages());
    }

    @Test
    void unknownArgumentHandlesExistingKitForConsoleAndMissingKit() {
        FakeMessages messages = new FakeMessages();
        messages.kitPrefix = "P";
        messages.put(KitMessage.COMMANDS_FOR_PLAYERS_ONLY, "players-only");
        messages.put(KitMessage.DOESNT_EXISTS, "missing <kit>");

        FakeTarget target = new FakeTarget();
        target.add(kit("Starter", KitType.NORMAL));

        KitCommandExecutor executor = new KitCommandExecutor(target, messages);
        TestConsoleSender sender = new TestConsoleSender();

        assertTrue(executor.execute(sender, "kit", new String[] {"Starter"}));
        assertEquals(Collections.singletonList("Pplayers-only"), sender.getMessages());
        assertNull(target.givenKit);

        sender.clearMessages();
        assertTrue(executor.execute(sender, "kit", new String[] {"Nope"}));
        assertEquals(Collections.singletonList("Pmissing Nope"), sender.getMessages());
    }

    @Test
    void reloadKeepsPrefixSnapshotWhileReadingLiveMessageText() {
        FakeMessages messages = new FakeMessages();
        messages.kitPrefix = "old-prefix";
        messages.put(KitMessage.DOESNT_EXISTS, "missing <kit>");
        messages.put(KitMessage.COMMANDS_NO_PERMISSION, "denied");

        KitCommandExecutor executor = new KitCommandExecutor(new FakeTarget(), messages);
        messages.kitPrefix = "new-prefix";
        messages.put(KitMessage.DOESNT_EXISTS, "absent <kit>");
        messages.put(KitMessage.COMMANDS_NO_PERMISSION, "forbidden");

        TestConsoleSender sender = new TestConsoleSender();
        assertTrue(executor.execute(sender, "kit", new String[] {"Nope"}));
        assertEquals(Collections.singletonList("old-prefixabsent Nope"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "kit", new String[] {"list"}));
        assertEquals(Collections.singletonList("old-prefixforbidden"), sender.getMessages());
    }

    @Test
    void subcommandChecksPlayerOnlyThenPermissionThenDispatchesCaseInsensitively() {
        FakeMessages messages = new FakeMessages();
        messages.kitPrefix = "P";
        messages.put(KitMessage.COMMANDS_FOR_PLAYERS_ONLY, "players-only");
        messages.put(KitMessage.COMMANDS_NO_PERMISSION, "no-permission");

        FakeTarget target = new FakeTarget();
        KitCommandExecutor executor = new KitCommandExecutor(target, messages);
        TestConsoleSender sender = new TestConsoleSender();

        assertTrue(executor.execute(sender, "kit", new String[] {"create"}));
        assertEquals(Collections.singletonList("Pplayers-only"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "kit", new String[] {"list"}));
        assertEquals(Collections.singletonList("Pno-permission"), sender.getMessages());
        assertNull(target.listedSender);

        TestConsoleSender permitted = new TestConsoleSender("lazarus.kits.list");
        assertTrue(executor.execute(permitted, "kit", new String[] {"LIST"}));
        assertSame(permitted, target.listedSender);
    }

    @Test
    void delayCommandParsesUnitsAndReportsUsageErrors() {
        FakeMessages messages = new FakeMessages();
        messages.kitPrefix = "P";
        messages.put(KitMessage.SET_DELAY_USAGE, "usage");
        messages.put(KitMessage.DOESNT_EXISTS, "missing <kit>");
        messages.put(KitMessage.COMMANDS_INVALID_DURATION, "invalid");
        messages.put(KitMessage.SET_DELAY_CHANGED, "<kit>:<delay>");

        FakeTarget target = new FakeTarget();
        KitData starter = kit("Starter", KitType.NORMAL);
        target.add(starter);

        KitCommandExecutor executor = new KitCommandExecutor(target, messages);
        TestConsoleSender sender = new TestConsoleSender("lazarus.kits.delay");

        assertTrue(executor.execute(sender, "kit", new String[] {"delay"}));
        assertEquals(Collections.singletonList("Pusage"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "kit", new String[] {"delay", "Missing", "10"}));
        assertEquals(Collections.singletonList("Pmissing Missing"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "kit", new String[] {"delay", "Starter", "abc"}));
        assertEquals(Collections.singletonList("Pinvalid"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "kit", new String[] {"delay", "Starter", "1h"}));
        assertEquals(3600, starter.getDelay());
        assertEquals(Collections.singletonList("PStarter:" + DurationFormatUtils.formatDurationWords(3600000L, true, true)),
            sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "kit", new String[] {"delay", "Starter", "-1"}));
        assertEquals(-1, starter.getDelay());
        assertEquals(Collections.singletonList("PStarter:" + DurationFormatUtils.formatDurationWords(-1000L, true, true)),
            sender.getMessages());
    }

    @Test
    void removeCommandProtectsSpecialKitsAndRemovesOthers() {
        FakeMessages messages = new FakeMessages();
        messages.kitPrefix = "P";
        messages.put(KitMessage.REMOVE_USAGE, "usage");
        messages.put(KitMessage.DOESNT_EXISTS, "missing <kit>");
        messages.put(KitMessage.REMOVE_CANNOT_REMOVE_SPECIAL_EVENT_KIT, "special");
        messages.put(KitMessage.REMOVE_REMOVED, "removed <kit>");

        FakeTarget target = new FakeTarget();
        KitData special = kit("King", KitType.SPECIAL);
        KitData normal = kit("Temp", KitType.NORMAL);
        target.add(special);
        target.add(normal);

        KitCommandExecutor executor = new KitCommandExecutor(target, messages);
        TestConsoleSender sender = new TestConsoleSender("lazarus.kits.remove");

        assertTrue(executor.execute(sender, "kit", new String[] {"remove"}));
        assertEquals(Collections.singletonList("Pusage"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "kit", new String[] {"remove", "King"}));
        assertEquals(Collections.singletonList("Pspecial"), sender.getMessages());
        assertNull(target.removedKit);

        sender.clearMessages();
        assertTrue(executor.execute(sender, "kit", new String[] {"remove", "Missing"}));
        assertEquals(Collections.singletonList("Pmissing Missing"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "kit", new String[] {"remove", "temp"}));
        assertEquals(Collections.singletonList("Premoved Temp"), sender.getMessages());
        assertSame(normal, target.removedKit);
    }

    @Test
    void tabCompletionFiltersByPrefixPermissionAndOrder() {
        KitCommandExecutor executor = new KitCommandExecutor(new FakeTarget(), new FakeMessages());

        TestConsoleSender sender = new TestConsoleSender();
        assertTrue(executor.tabComplete(sender, "kit", new String[] {""}).isEmpty());

        TestConsoleSender all = new TestConsoleSender("lazarus.kits.create", "lazarus.kits.delay",
            "lazarus.kits.edit", "lazarus.kits.give", "lazarus.kits.list", "lazarus.kits.remove");
        assertEquals(Arrays.asList("create", "delay", "edit", "give", "list", "remove"),
            executor.tabComplete(all, "kit", new String[] {""}));
        assertEquals(Collections.singletonList("edit"),
            executor.tabComplete(all, "kit", new String[] {"E"}));
        assertEquals(Collections.singletonList("give"),
            executor.tabComplete(all, "kit", new String[] {"g"}));

        TestConsoleSender limited = new TestConsoleSender("lazarus.kits.list", "lazarus.kits.give");
        assertEquals(Arrays.asList("give", "list"),
            executor.tabComplete(limited, "kit", new String[] {""}));

        assertNull(executor.tabComplete(all, "kit", new String[0]));
        assertNull(executor.tabComplete(all, "kit", new String[] {"delay", "x"}));
    }

    @Test
    void disableClearsSubcommands() {
        FakeMessages messages = new FakeMessages();
        messages.kitPrefix = "P";
        messages.put(KitMessage.DOESNT_EXISTS, "missing <kit>");

        FakeTarget target = new FakeTarget();
        KitCommandExecutor executor = new KitCommandExecutor(target, messages);
        TestConsoleSender sender = new TestConsoleSender("lazarus.kits.delay");

        assertFalse(executor.tabComplete(sender, "kit", new String[] {""}).isEmpty());

        executor.disable();

        assertTrue(executor.tabComplete(sender, "kit", new String[] {""}).isEmpty());
        assertTrue(executor.execute(sender, "kit", new String[] {"delay", "Starter", "10"}));
        assertEquals(Collections.singletonList("Pmissing delay"), sender.getMessages());
    }

    private static KitData kit(String name, KitType type) {
        KitData kit = new KitData();
        kit.setName(name);
        kit.setType(type);
        kit.setPermission("lazarus.kit." + name);
        return kit;
    }

    private static final class FakeMessages implements KitMessages {

        private String kitPrefix = "";
        private String prefix = "";
        private List<String> playerUsage = new ArrayList<>();
        private List<String> adminUsage = new ArrayList<>();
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
            return this.prefix;
        }

        @Override
        public List<String> playerUsage() {
            return this.playerUsage;
        }

        @Override
        public List<String> adminUsage() {
            return this.adminUsage;
        }

        @Override
        public String message(KitMessage message) {
            String value = this.messages.get(message);
            return value != null ? value : message.name();
        }
    }

    private static final class FakeTarget implements KitCommandTarget {

        private final Map<String, KitData> kits = new HashMap<>();
        private KitData removedKit;
        private CommandSender listedSender;
        private Player editedPlayer;
        private KitData editedKit;
        private Player givenPlayer;
        private KitData givenKit;
        private CommandSender giveSender;
        private Player giveCommandPlayer;
        private KitData giveCommandKit;
        private String createdName;
        private KitType createdType;
        private int createdDelay;

        private void add(KitData kit) {
            this.kits.put(kit.getName(), kit);
        }

        @Override
        public KitData getKit(String name) {
            for (KitData kit : this.kits.values()) {
                if (kit.getName().equalsIgnoreCase(name)) {
                    return kit;
                }
            }
            return null;
        }

        @Override
        public void createKit(String name, KitType kitType, int delay) {
            this.createdName = name;
            this.createdType = kitType;
            this.createdDelay = delay;
        }

        @Override
        public void removeKit(KitData kit) {
            this.removedKit = kit;
            this.kits.remove(kit.getName());
        }

        @Override
        public void editKit(Player player, KitData kit) {
            this.editedPlayer = player;
            this.editedKit = kit;
        }

        @Override
        public void listKits(CommandSender sender) {
            this.listedSender = sender;
        }

        @Override
        public void giveKit(Player player, KitData kit) {
            this.givenPlayer = player;
            this.givenKit = kit;
        }

        @Override
        public void giveKitWithCommand(CommandSender sender, Player player, KitData kit) {
            this.giveSender = sender;
            this.giveCommandPlayer = player;
            this.giveCommandKit = kit;
        }
    }
}
