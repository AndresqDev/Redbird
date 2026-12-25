package me.qiooip.lazarus.modules.dragon.bukkit.command;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonBroadcasts;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonFormatter;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonMessages;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonSettings;
import me.qiooip.lazarus.modules.dragon.support.TestConsoleSender;
import me.qiooip.lazarus.modules.dragon.support.TestDragonPlayer;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DragonCommandTest {

    private DragonApi api;
    private FakeDragonMessages messages;
    private FakeDragonBroadcasts broadcasts;
    private FakeDragonSettings settings;
    private FakeDragonFormatter formatter;
    private LootApi lootApi;
    private DragonCommandExecutor executor;
    private TestDragonPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(DragonApi.class);
        this.messages = new FakeDragonMessages();
        this.broadcasts = new FakeDragonBroadcasts();
        this.settings = new FakeDragonSettings();
        this.formatter = new FakeDragonFormatter();
        this.lootApi = mock(LootApi.class);
        this.executor = new DragonCommandExecutor(this.api, this.messages, this.broadcasts, this.settings,
            this.formatter, () -> this.lootApi);
        this.player = new TestDragonPlayer("Player");
    }

    private boolean execute(CommandSender sender, String... args) {
        return this.executor.execute(sender, "enderdragon", args);
    }

    @Test
    void usageUnknownCommandsAndCapturedPrefix() {
        assertTrue(this.execute(this.player.asPlayer()));
        assertEquals(Collections.singletonList("PLAYER_USAGE"), this.player.messages());

        this.player.clearMessages();
        this.messages.playerUsage = Collections.singletonList("LIVE_PLAYER");
        this.execute(this.player.asPlayer());
        assertEquals(Collections.singletonList("LIVE_PLAYER"), this.player.messages());

        this.player.clearMessages();
        this.player.permission("lazarus.enderdragon.admin");
        this.messages.adminUsage = new java.util.ArrayList<>(Arrays.asList("ADMIN1", "ADMIN2"));
        this.execute(this.player.asPlayer());
        assertEquals(Arrays.asList("ADMIN1", "ADMIN2"), this.player.messages());

        this.player.clearMessages();
        this.messages.prefix = "LIVE";
        this.messages.put(DragonMessage.COMMANDS_COMMAND_NOT_FOUND, "LIVE_NOT_FOUND <command>");
        this.execute(this.player.asPlayer(), "bogus", "ignored");
        assertEquals(Collections.singletonList("PLIVE_NOT_FOUND bogus"), this.player.messages());
    }

    @Test
    void permissionDenialsUseCapturedPrefixForEveryRestrictedSubcommand() {
        this.messages.prefix = "LIVE";
        for(String sub : new String[]{"sethealth", "setspawn", "start", "stop", "teleport", "tp"}) {
            this.player.clearMessages();
            this.execute(this.player.asPlayer(), sub, "5");
            assertEquals(Collections.singletonList("PNO_PERMISSION"), this.player.messages(),
                "subcommand " + sub);
        }
        verify(this.api, never()).changeDragonHealth(anyInt());
        verify(this.api, never()).setSpawnLocation(any());
        verify(this.api, never()).startEnderDragon(any());
        verify(this.api, never()).stopEnderDragon(anyBoolean());
        verify(this.api, never()).teleportToDragon(any());
    }

    @Test
    void consoleOnlySubcommandsReturnForPlayersOnlyBeforePermissionChecks() {
        TestConsoleSender console = new TestConsoleSender("lazarus.enderdragon.setspawn",
            "lazarus.enderdragon.tp", "lazarus.enderdragon.admin");
        for(String sub : new String[]{"loot", "setspawn", "teleport", "tp"}) {
            console.clearMessages();
            this.execute(console, sub);
            assertEquals(Collections.singletonList("PFOR_PLAYERS_ONLY"), console.getMessages(),
                "subcommand " + sub);
        }
    }

    @Test
    void infoReadsSettingsMessagesFormatterAndSpawnLive() {
        this.messages.infoLines = new java.util.ArrayList<>(Arrays.asList(
            "H=<health> L=<location>", "SECOND"));
        this.settings.health = 777;

        this.execute(this.player.asPlayer(), "info", "extra");

        assertEquals(Arrays.asList("H=777 L=INFO_SPAWN_NOT_SET", "SECOND"), this.player.messages());

        this.player.clearMessages();
        Location spawn = new Location(null, 1.5D, 2.5D, 3.5D);
        when(this.api.getSpawnLocation()).thenReturn(spawn);
        this.settings.health = 901;
        this.messages.infoLines.set(0, "CHANGED <health> <location>");

        this.execute(this.player.asPlayer(), "info");

        assertEquals(Arrays.asList("CHANGED 901 LOCW:1,2,3", "SECOND"), this.player.messages());
    }

    @Test
    void lootOpensEnderDragonLootAndPropagatesMissingLoot() {
        LootData loot = mock(LootData.class);
        Inventory inventory = mock(Inventory.class);
        when(loot.getInventory()).thenReturn(inventory);
        when(this.lootApi.getLootByName("EnderDragon")).thenReturn(loot);

        this.execute(this.player.asPlayer(), "loot", "ignored");

        assertEquals(Collections.singletonList(inventory), this.player.openedInventories());
        assertTrue(this.player.messages().isEmpty());

        when(this.lootApi.getLootByName("EnderDragon")).thenReturn(null);
        assertThrows(NullPointerException.class, () -> this.execute(this.player.asPlayer(), "loot"));
    }

    @Test
    void setHealthValidatesUsageActiveNumberAndBroadcastsAbsoluteAmount() {
        this.player.permission("lazarus.enderdragon.sethealth");
        this.messages.prefix = "LIVE";

        this.execute(this.player.asPlayer(), "sethealth");
        assertEquals(Collections.singletonList("LIVESET_HEALTH_USAGE"), this.player.messages());

        this.player.clearMessages();
        this.execute(this.player.asPlayer(), "sethealth", "abc");
        assertEquals(Collections.singletonList("LIVENOT_RUNNING"), this.player.messages());
        verify(this.api, never()).changeDragonHealth(anyInt());

        when(this.api.isActive()).thenReturn(true);
        this.player.clearMessages();
        this.execute(this.player.asPlayer(), "sethealth", "abc");
        assertEquals(Collections.singletonList("PINVALID_NUMBER"), this.player.messages());
        verify(this.api, never()).changeDragonHealth(anyInt());
        assertTrue(this.broadcasts.messages.isEmpty());

        this.player.clearMessages();
        this.execute(this.player.asPlayer(), "sethealth", "-7", "ignored");
        assertEquals(Collections.emptyList(), this.player.messages());
        verify(this.api).changeDragonHealth(7);
        assertEquals(Collections.singletonList("LIVESET_HEALTH_CHANGED 7"), this.broadcasts.messages());

        this.broadcasts.messages.clear();
        this.execute(this.player.asPlayer(), "sethealth", "+005");
        verify(this.api).changeDragonHealth(5);
        assertEquals(Collections.singletonList("LIVESET_HEALTH_CHANGED 5"), this.broadcasts.messages());

        this.broadcasts.messages.clear();
        this.execute(this.player.asPlayer(), "sethealth", "-2147483648");
        verify(this.api).changeDragonHealth(-2147483648);
        assertEquals(Collections.singletonList("LIVESET_HEALTH_CHANGED -2147483648"),
            this.broadcasts.messages());

        this.broadcasts.messages.clear();
        this.execute(this.player.asPlayer(), "sethealth", "2147483648");
        verify(this.api, org.mockito.Mockito.times(3)).changeDragonHealth(anyInt());
        assertEquals(Collections.singletonList("PINVALID_NUMBER"), this.player.messages().subList(
            this.player.messages().size() - 1, this.player.messages().size()));
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void setSpawnRejectsNonEndAndSavesEndLocationThenMessagesPlayer() {
        this.player.permission("lazarus.enderdragon.setspawn");
        this.messages.prefix = "LIVE";

        this.execute(this.player.asPlayer(), "setspawn");
        assertEquals(Collections.singletonList("LIVESET_SPAWN_NOT_IN_END"), this.player.messages());
        verify(this.api, never()).setSpawnLocation(any());

        this.player.clearMessages();
        this.player.environment(World.Environment.THE_END)
            .location(new Location(null, 1.5D, 2.5D, 3.5D));
        this.execute(this.player.asPlayer(), "setspawn", "ignored");

        verify(this.api).setSpawnLocation(this.player.asPlayer());
        assertEquals(Collections.singletonList("LIVESET_SPAWN_SET LOC:1,2,3"), this.player.messages());
    }

    @Test
    void startChecksActiveAndDelegatesToApi() {
        this.player.permission("lazarus.enderdragon.start");
        this.messages.prefix = "LIVE";
        when(this.api.isActive()).thenReturn(true);

        this.execute(this.player.asPlayer(), "start");
        assertEquals(Collections.singletonList("LIVEALREADY_RUNNING"), this.player.messages());
        verify(this.api, never()).startEnderDragon(any());

        this.player.clearMessages();
        when(this.api.isActive()).thenReturn(false);
        TestConsoleSender console = new TestConsoleSender("lazarus.enderdragon.start");
        this.execute(console, "start", "ignored");

        verify(this.api).startEnderDragon(console);
        assertTrue(console.getMessages().isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void stopChecksActiveStopsRemovingEntityAndBroadcastsLiveMessage() {
        this.player.permission("lazarus.enderdragon.stop");
        this.messages.prefix = "LIVE";

        this.execute(this.player.asPlayer(), "stop");
        assertEquals(Collections.singletonList("LIVENOT_RUNNING"), this.player.messages());
        verify(this.api, never()).stopEnderDragon(anyBoolean());
        assertTrue(this.broadcasts.messages.isEmpty());

        this.player.clearMessages();
        when(this.api.isActive()).thenReturn(true);
        this.execute(this.player.asPlayer(), "stop", "ignored");

        verify(this.api).stopEnderDragon(true);
        assertEquals(Collections.singletonList("LIVESTOPPED"), this.broadcasts.messages());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void teleportAndAliasRequireActiveDragonAndDelegatePlayer() {
        this.player.permission("lazarus.enderdragon.tp");
        this.messages.prefix = "LIVE";

        this.execute(this.player.asPlayer(), "teleport");
        assertEquals(Collections.singletonList("LIVENOT_RUNNING"), this.player.messages());
        verify(this.api, never()).teleportToDragon(any());

        this.player.clearMessages();
        when(this.api.isActive()).thenReturn(true);
        this.execute(this.player.asPlayer(), "tp", "ignored");
        verify(this.api).teleportToDragon(this.player.asPlayer());

        this.execute(this.player.asPlayer(), "TP");
        this.execute(this.player.asPlayer(), "TeLePoRt");
        verify(this.api, org.mockito.Mockito.times(3)).teleportToDragon(this.player.asPlayer());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void tabCompleteHonorsArgumentCountPrefixCasePermissionsAndOrder() {
        assertNull(this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[0]));
        assertNull(this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{"a", "b"}));
        assertEquals(Arrays.asList("info", "loot"),
            this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{""}));
        assertEquals(Collections.singletonList("loot"),
            this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{"L"}));
        assertEquals(Collections.emptyList(),
            this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{"s"}));
        assertEquals(Collections.emptyList(),
            this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{"tp"}));

        this.player.permission("lazarus.enderdragon.sethealth");
        assertEquals(Collections.singletonList("sethealth"),
            this.executor.tabComplete(this.player.asPlayer(), "alias", new String[]{"s"}));

        this.player.permission("lazarus.enderdragon.setspawn");
        this.player.permission("lazarus.enderdragon.start");
        this.player.permission("lazarus.enderdragon.stop");
        this.player.permission("lazarus.enderdragon.tp");
        assertEquals(Arrays.asList("info", "loot", "sethealth", "setspawn", "start", "stop", "teleport"),
            this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{""}));
        assertEquals(Arrays.asList("sethealth", "setspawn", "start", "stop"),
            this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{"s"}));
        assertEquals(Arrays.asList("sethealth", "setspawn"),
            this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{"SET"}));
        assertEquals(Collections.singletonList("teleport"),
            this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{"t"}));
        assertEquals(Collections.singletonList("info"),
            this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{"info"}));
        assertEquals(Collections.emptyList(),
            this.executor.tabComplete(this.player.asPlayer(), "enderdragon", new String[]{"unknown"}));
    }

    @Test
    void disabledExecutorClearsSubcommands() {
        this.executor.disable();
        this.messages.prefix = "LIVE";
        this.execute(this.player.asPlayer(), "info");
        assertEquals(Collections.singletonList("PNOT_FOUND info"), this.player.messages());
    }
}
