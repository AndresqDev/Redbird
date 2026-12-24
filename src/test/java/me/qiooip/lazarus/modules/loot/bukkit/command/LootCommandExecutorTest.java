package me.qiooip.lazarus.modules.loot.bukkit.command;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.modules.loot.bukkit.LootService;
import me.qiooip.lazarus.modules.loot.support.FakeLootMessages;
import me.qiooip.lazarus.modules.loot.support.FakeLootRepository;
import me.qiooip.lazarus.modules.loot.support.FakeLootSettings;
import me.qiooip.lazarus.modules.loot.support.LootTestSupport;
import me.qiooip.lazarus.modules.loot.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.loot.support.TestConsoleSender;
import me.qiooip.lazarus.modules.loot.support.TestInventories;
import me.qiooip.lazarus.modules.loot.support.TestPlayer;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LootCommandExecutorTest {

    private FakeLootRepository repository;
    private FakeLootSettings settings;
    private FakeLootMessages messages;
    private RecordingListenerRegistrar listeners;
    private List<Runnable> asyncTasks;

    @BeforeEach
    void setUp() {
        this.repository = new FakeLootRepository();
        this.settings = new FakeLootSettings();
        this.messages = LootTestSupport.messages();
        this.listeners = new RecordingListenerRegistrar();
        this.asyncTasks = new ArrayList<>();

        this.repository.loaded.add(LootTestSupport.loot("Conquest", -1,
            TestInventories.create(9, "inv-conquest"), new ItemStack[2]));
        this.repository.loaded.add(LootTestSupport.loot("EnderDragon", 7,
            TestInventories.create(9, "inv-enderdragon"), new ItemStack[1]));
        this.repository.loaded.add(LootTestSupport.loot("DTC", 0,
            TestInventories.create(9, "inv-dtc"), new ItemStack[0]));
    }

    private LootService startService() {
        LootService service = new LootService(this.repository, this.settings, this.messages, this.listeners);
        service.start();
        return service;
    }

    private LootCommandExecutor newExecutor(LootService service) {
        return new LootCommandExecutor(service, this.messages, task -> this.asyncTasks.add(task));
    }

    @Test
    void noArgumentsShowsLiveAdminOrPlayerUsage() {
        LootCommandExecutor executor = this.newExecutor(this.startService());
        TestConsoleSender admin = new TestConsoleSender("lazarus.loot.admin");

        assertTrue(executor.execute(admin, "loot", new String[0]));
        assertEquals(Arrays.asList("a1", "a2", "a3"), admin.getMessages());

        admin.clearMessages();
        this.messages.adminUsage = new ArrayList<>(Collections.singletonList("live-admin"));
        assertTrue(executor.execute(admin, "loot", new String[0]));
        assertEquals(Collections.singletonList("live-admin"), admin.getMessages());

        TestConsoleSender player = new TestConsoleSender();
        assertTrue(executor.execute(player, "loot", new String[0]));
        assertEquals(Arrays.asList("p1", "p2"), player.getMessages());

        player.clearMessages();
        this.messages.playerUsage = new ArrayList<>(Arrays.asList("live1", "live2"));
        assertTrue(executor.execute(player, "loot", new String[0]));
        assertEquals(Arrays.asList("live1", "live2"), player.getMessages());
    }

    @Test
    void prefixIsSnapshotWhileMessageTextsStayLive() {
        LootCommandExecutor executor = this.newExecutor(this.startService());
        TestConsoleSender sender = new TestConsoleSender();

        assertTrue(executor.execute(sender, "loot", new String[] {"missing"}));
        assertEquals(Collections.singletonList("PNOTFOUND missing"), sender.getMessages());

        this.messages.prefix = "X";
        this.messages.put(LootMessage.COMMANDS_COMMAND_NOT_FOUND, "NF <command>");
        sender.clearMessages();

        assertTrue(executor.execute(sender, "loot", new String[] {"Other"}));
        assertEquals(Collections.singletonList("PNF Other"), sender.getMessages());

        TestConsoleSender clearSender = new TestConsoleSender("lazarus.loot.clear");
        assertTrue(executor.execute(clearSender, "loot", new String[] {"clear"}));
        assertEquals(Collections.singletonList("PCLEAR_USAGE"), clearSender.getMessages());
    }

    @Test
    void consoleChecksPlayerOnlyBeforePermissionAndSubcommandArguments() {
        LootCommandExecutor executor = this.newExecutor(this.startService());
        TestConsoleSender console = new TestConsoleSender();

        assertTrue(executor.execute(console, "loot", new String[] {"edit"}));
        assertEquals(Collections.singletonList("PPLAYERS"), console.getMessages());

        console.clearMessages();
        assertTrue(executor.execute(console, "loot", new String[] {"view"}));
        assertEquals(Collections.singletonList("PPLAYERS"), console.getMessages());

        console.clearMessages();
        assertTrue(executor.execute(console, "loot", new String[] {"clear"}));
        assertEquals(Collections.singletonList("PNOPERM"), console.getMessages());

        console.clearMessages();
        assertTrue(executor.execute(console, "loot", new String[] {"setamount", "Conquest", "5"}));
        assertEquals(Collections.singletonList("PNOPERM"), console.getMessages());

        console.clearMessages();
        assertTrue(executor.execute(console, "loot", new String[] {"list"}));
        assertTrue(console.getMessages().isEmpty());
        assertEquals(1, this.asyncTasks.size());
        this.asyncTasks.remove(0).run();
        assertEquals("HEADER", console.getMessages().get(0));

        TestConsoleSender consoleWithEditPermission = new TestConsoleSender("lazarus.loot.edit");
        assertTrue(executor.execute(consoleWithEditPermission, "loot", new String[] {"edit", "Conquest"}));
        assertEquals(Collections.singletonList("PPLAYERS"), consoleWithEditPermission.getMessages());
    }

    @Test
    void clearValidatesArgsLooksUpIgnoringCaseClearsInventoryAndUsesLootName() {
        LootService service = this.startService();
        LootData conquest = service.getLootByName("Conquest");
        Inventory inventory = conquest.getInventory();
        inventory.setItem(0, new ItemStack(Material.DIAMOND));
        inventory.setItem(1, new ItemStack(Material.AIR));
        inventory.setItem(2, null);
        LootCommandExecutor executor = this.newExecutor(service);
        TestConsoleSender sender = new TestConsoleSender("lazarus.loot.clear");

        assertTrue(executor.execute(sender, "loot", new String[] {"clear"}));
        assertEquals(Collections.singletonList("PCLEAR_USAGE"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"clear", "Missing"}));
        assertEquals(Collections.singletonList("PMISSING Missing"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"CLEAR"}));
        assertEquals(Collections.singletonList("PCLEAR_USAGE"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"clear", "conquest", "ignored"}));
        assertEquals(0, conquest.getItems().length);
        assertEquals(Collections.singletonList("PCLEARED Conquest"), sender.getMessages());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void setAmountValidatesAndAppliesAbsoluteValueWithRawArgumentEcho() {
        LootService service = this.startService();
        LootData conquest = service.getLootByName("Conquest");
        LootData enderDragon = service.getLootByName("EnderDragon");
        LootCommandExecutor executor = this.newExecutor(service);
        TestConsoleSender sender = new TestConsoleSender("lazarus.loot.setamount");

        assertTrue(executor.execute(sender, "loot", new String[] {"setamount"}));
        assertEquals(Collections.singletonList("PSETAMOUNT_USAGE"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"setamount", "Conquest"}));
        assertEquals(Collections.singletonList("PSETAMOUNT_USAGE"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"setamount", "Missing", "5"}));
        assertEquals(Collections.singletonList("PMISSING Missing"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"setamount", "Conquest", "abc"}));
        assertEquals(Collections.singletonList("PINVALIDNUM"), sender.getMessages());
        assertEquals(-1, conquest.getAmount());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"setamount", "Conquest", "1.5"}));
        assertEquals(Collections.singletonList("PINVALIDNUM"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"setamount", "Conquest", "2147483648"}));
        assertEquals(Collections.singletonList("PINVALIDNUM"), sender.getMessages());
        assertEquals(-1, conquest.getAmount());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"setamount", "Conquest", "-5"}));
        assertEquals(5, conquest.getAmount());
        assertEquals(Collections.singletonList("PCHANGED Conquest -5"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"setamount", "conquest", "+7", "ignored"}));
        assertEquals(7, conquest.getAmount());
        assertEquals(Collections.singletonList("PCHANGED Conquest +7"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"setamount", "Conquest", "0"}));
        assertEquals(0, conquest.getAmount());
        assertEquals(Collections.singletonList("PCHANGED Conquest 0"), sender.getMessages());

        sender.clearMessages();
        assertTrue(executor.execute(sender, "loot", new String[] {"setamount", "EnderDragon", "-2147483648"}));
        assertEquals(Integer.MIN_VALUE, enderDragon.getAmount());
        assertEquals(Collections.singletonList("PCHANGED EnderDragon -2147483648"), sender.getMessages());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void editAndViewMirrorPlayerChecksArgsLookupAndOpenInventory() {
        LootService service = this.startService();
        LootData conquest = service.getLootByName("Conquest");
        LootCommandExecutor executor = this.newExecutor(service);

        TestPlayer editor = new TestPlayer("Editor").permission("lazarus.loot.edit");
        assertTrue(executor.execute(editor.asPlayer(), "loot", new String[] {"edit"}));
        assertEquals(Collections.singletonList("PEDIT_USAGE"), editor.messages());

        editor.clearMessages();
        assertTrue(executor.execute(editor.asPlayer(), "loot", new String[] {"edit", "Missing"}));
        assertEquals(Collections.singletonList("PMISSING Missing"), editor.messages());

        editor.clearMessages();
        assertTrue(executor.execute(editor.asPlayer(), "loot", new String[] {"edit", "conquest", "ignored"}));
        assertTrue(editor.messages().isEmpty());
        assertEquals(Collections.singletonList(conquest.getInventory()), editor.openedInventories());

        TestPlayer unauthorized = new TestPlayer("Unauthorized");
        assertTrue(executor.execute(unauthorized.asPlayer(), "loot", new String[] {"edit", "Conquest"}));
        assertEquals(Collections.singletonList("PNOPERM"), unauthorized.messages());
        assertTrue(unauthorized.openedInventories().isEmpty());

        TestPlayer viewer = new TestPlayer("Viewer");
        assertTrue(executor.execute(viewer.asPlayer(), "loot", new String[] {"view"}));
        assertEquals(Collections.singletonList("PVIEW_USAGE"), viewer.messages());

        viewer.clearMessages();
        assertTrue(executor.execute(viewer.asPlayer(), "loot", new String[] {"view", "Missing"}));
        assertEquals(Collections.singletonList("PMISSING Missing"), viewer.messages());

        viewer.clearMessages();
        assertTrue(executor.execute(viewer.asPlayer(), "loot", new String[] {"view", "CONQUEST", "ignored"}));
        assertTrue(viewer.messages().isEmpty());
        assertEquals(Collections.singletonList(conquest.getInventory()), viewer.openedInventories());
        assertSame(conquest.getInventory(), viewer.openedInventories().get(0));
    }

    @Test
    void listRunsAsyncFormatsSortedLootsAndReadsLiveValues() {
        this.repository.loaded.add(LootTestSupport.loot("Zeta", -1,
            TestInventories.create(9, "inv-zeta"), new ItemStack[1]));
        this.repository.loaded.add(LootTestSupport.loot("alpha", -2,
            TestInventories.create(9, "inv-alpha"), new ItemStack[2]));
        this.repository.loaded.add(LootTestSupport.loot("Beta", 5,
            TestInventories.create(9, "inv-beta"), new ItemStack[3]));
        this.settings.defaultRewardAmount = 9;
        LootService service = this.startService();
        LootCommandExecutor executor = this.newExecutor(service);
        TestConsoleSender sender = new TestConsoleSender();

        assertTrue(executor.execute(sender, "loot", new String[] {"list", "ignored"}));
        assertTrue(sender.getMessages().isEmpty());
        assertEquals(1, this.asyncTasks.size());
        assertTrue(this.repository.saved.isEmpty());

        this.asyncTasks.remove(0).run();

        assertEquals(Arrays.asList(
            "HEADER",
            "TITLE",
            "Beta|3|5",
            "Conquest|2|9",
            "DTC|0|0",
            "EnderDragon|1|7",
            "Zeta|1|9",
            "alpha|2|-2",
            "FOOTER"
        ), sender.getMessages());

        this.settings.defaultRewardAmount = 4;
        this.messages.put(LootMessage.COMMAND_HEADER, "H2");
        this.messages.put(LootMessage.LIST_TITLE, "T2");
        this.messages.put(LootMessage.COMMAND_FOOTER, "F2");
        this.messages.put(LootMessage.LIST_FORMAT, "<amount>:<loot>:<itemcount>");
        TestConsoleSender secondSender = new TestConsoleSender();

        assertTrue(executor.execute(secondSender, "loot", new String[] {"list"}));
        assertEquals(1, this.asyncTasks.size());
        this.asyncTasks.remove(0).run();

        assertEquals(Arrays.asList(
            "H2",
            "T2",
            "5:Beta:3",
            "4:Conquest:2",
            "0:DTC:0",
            "7:EnderDragon:1",
            "4:Zeta:1",
            "-2:alpha:2",
            "F2"
        ), secondSender.getMessages());
    }

    @Test
    void tabCompletionFiltersPermissionsPrefixLengthAndDisableClearsSubcommands() {
        LootCommandExecutor executor = this.newExecutor(this.startService());
        TestConsoleSender none = new TestConsoleSender();

        assertEquals(Arrays.asList("list", "view"), executor.tabComplete(none, "loot", new String[] {""}));
        assertTrue(executor.tabComplete(none, "loot", new String[] {"C"}).isEmpty());
        assertEquals(Collections.singletonList("view"), executor.tabComplete(none, "loot", new String[] {"view"}));
        assertNull(executor.tabComplete(none, "loot", new String[0]));
        assertNull(executor.tabComplete(none, "loot", new String[] {"view", "x"}));

        TestConsoleSender all = new TestConsoleSender("lazarus.loot.clear", "lazarus.loot.edit",
            "lazarus.loot.setamount");
        assertEquals(Arrays.asList("clear", "edit", "list", "setamount", "view"),
            executor.tabComplete(all, "loot", new String[] {""}));
        assertEquals(Collections.singletonList("edit"), executor.tabComplete(all, "loot", new String[] {"E"}));
        assertEquals(Collections.singletonList("clear"), executor.tabComplete(all, "loot", new String[] {"Cl"}));

        TestConsoleSender limited = new TestConsoleSender("lazarus.loot.clear");
        assertEquals(Arrays.asList("clear", "list", "view"),
            executor.tabComplete(limited, "loot", new String[] {""}));

        executor.disable();

        assertTrue(executor.tabComplete(all, "loot", new String[] {""}).isEmpty());
        TestConsoleSender sender = new TestConsoleSender("lazarus.loot.clear");
        assertTrue(executor.execute(sender, "loot", new String[] {"clear", "Conquest"}));
        assertEquals(Collections.singletonList("PNOTFOUND clear"), sender.getMessages());
    }
}
