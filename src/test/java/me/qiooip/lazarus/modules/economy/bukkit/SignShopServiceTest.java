package me.qiooip.lazarus.modules.economy.bukkit;

import me.qiooip.lazarus.modules.economy.api.SignShopMessage;
import me.qiooip.lazarus.modules.economy.support.FakeEconomyApi;
import me.qiooip.lazarus.modules.economy.support.FakePlayer;
import me.qiooip.lazarus.modules.economy.support.FakeSignShopItems;
import me.qiooip.lazarus.modules.economy.support.FakeSignShopMessages;
import me.qiooip.lazarus.modules.economy.support.FakeSignShopScheduler;
import me.qiooip.lazarus.modules.economy.support.FakeSignShopSettings;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignShopServiceTest {

    private FakeSignShopSettings settings;
    private FakeSignShopMessages messages;
    private FakeSignShopItems items;
    private FakeSignShopScheduler scheduler;
    private FakeEconomyApi economy;
    private SignShopService service;
    private SignShopListener listener;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSignShopSettings();
        this.messages = new FakeSignShopMessages();
        this.items = new FakeSignShopItems();
        this.scheduler = new FakeSignShopScheduler();
        this.economy = new FakeEconomyApi();
        this.service = new SignShopService(this.economy, this.settings, this.messages, this.items, this.scheduler);
        this.service.start();
        this.listener = new SignShopListener(this.service);
    }

    @Test
    void signChangeRewritesBuyAndSellTemplatesWithPermission() {
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");

        Location buyLocation = this.location(1, 64, 1);
        SignChangeEvent buyEvent = this.signChange(alice.asPlayer(), buyLocation,
            "[BuY]", "Diamond", "5", "$10");
        this.listener.onSignChange(buyEvent);

        verify(buyEvent).setLine(0, "&a[Buy]");
        verify(buyEvent).setLine(1, "Diamond");
        verify(buyEvent).setLine(2, "5");
        verify(buyEvent).setLine(3, "$10");

        Location sellLocation = this.location(2, 64, 1);
        SignChangeEvent sellEvent = this.signChange(alice.asPlayer(), sellLocation,
            "[SeLl]", "Diamond", "3", "$100");
        this.listener.onSignChange(sellEvent);

        verify(sellEvent).setLine(0, "&c[Sell]");
        verify(sellEvent).setLine(1, "Diamond");
        verify(sellEvent).setLine(2, "3");
        verify(sellEvent).setLine(3, "$100");
    }

    @Test
    void signChangeIgnoredWithoutPermission() {
        FakePlayer alice = new FakePlayer("Alice");
        SignChangeEvent event = this.signChange(alice.asPlayer(), this.location(1, 64, 1),
            "[buy]", "Diamond", "5", "$10");

        this.listener.onSignChange(event);

        verify(event, never()).setLine(anyInt(), anyString());
        assertTrue(this.items.parseRequests().isEmpty());
        assertTrue(alice.messages().isEmpty());
    }

    @Test
    void lineIndicesUseStartSnapshotAndFormattingReadsLiveSettings() {
        FakeSignShopSettings customSettings = new FakeSignShopSettings(
            Arrays.asList("&a[Buy]", "$<price>", "<material>", "<amount>"),
            Arrays.asList("&c[Sell]", "<amount>", "<price>", "<material>"));
        SignShopService customService = new SignShopService(
            this.economy, customSettings, this.messages, this.items, this.scheduler);
        customService.start();
        SignShopListener customListener = new SignShopListener(customService);
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");

        customSettings.buySignLines(Arrays.asList("&b[Buy]", "<amount>c", "<price>p", "<material>m"));
        SignChangeEvent event = this.signChange(alice.asPlayer(), this.location(1, 64, 1),
            "[buy]", "$10", "Diamond", "5");
        customListener.onSignChange(event);

        verify(event).setLine(0, "&b[Buy]");
        verify(event).setLine(1, "5c");
        verify(event).setLine(2, "10p");
        verify(event).setLine(3, "Diamondm");
    }

    @Test
    void lineIndicesFallBackToDefaultPositionsWhenPlaceholdersAreMissing() {
        FakeSignShopSettings customSettings = new FakeSignShopSettings(
            Arrays.asList("&a[Buy]", "Diamond", "5", "10"),
            Arrays.asList("&c[Sell]", "Diamond", "2", "20"));
        SignShopService customService = new SignShopService(
            this.economy, customSettings, this.messages, this.items, this.scheduler);
        customService.start();
        SignShopListener customListener = new SignShopListener(customService);
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");

        SignChangeEvent event = this.signChange(alice.asPlayer(), this.location(1, 64, 1),
            "[buy]", "Diamond", "5", "10");
        customListener.onSignChange(event);

        verify(event).setLine(0, "&a[Buy]");
        verify(event).setLine(1, "Diamond");
        verify(event).setLine(2, "5");
        verify(event).setLine(3, "10");
        assertEquals(Collections.singletonList("Diamond"), this.items.parseRequests());
    }

    @Test
    void invalidMaterialSendsPrefixedLiveMessageAndDoesNotCache() {
        this.messages.prefix("PX");
        this.messages.put(SignShopMessage.INVALID_MATERIAL, "bad-material");
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Location location = this.location(1, 64, 1);
        SignChangeEvent invalid = this.signChange(player, location, "[buy]", "Unknown", "5", "$10");

        this.listener.onSignChange(invalid);

        assertEquals(Collections.singletonList("PXbad-material"), alice.messages());
        verify(invalid, never()).setLine(anyInt(), anyString());
        assertEquals(Collections.singletonList("Unknown"), this.items.parseRequests());

        this.registerDiamond();
        SignChangeEvent valid = this.signChange(player, location, "[buy]", "Diamond", "5", "$10");
        this.listener.onSignChange(valid);

        verify(valid).setLine(1, "Diamond");
        assertEquals(2, this.items.parseRequests().size());
    }

    @Test
    void invalidAmountSendsPrefixedLiveMessageAndDoesNotCache() {
        this.messages.prefix("PX");
        this.messages.put(SignShopMessage.INVALID_AMOUNT, "bad-amount");
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Location location = this.location(1, 64, 1);
        SignChangeEvent invalid = this.signChange(alice.asPlayer(), location,
            "[buy]", "Diamond", "abc", "$10");

        this.listener.onSignChange(invalid);

        assertEquals(Collections.singletonList("PXbad-amount"), alice.messages());
        verify(invalid, never()).setLine(anyInt(), anyString());

        SignChangeEvent valid = this.signChange(alice.asPlayer(), location,
            "[buy]", "Diamond", "5", "$10");
        this.listener.onSignChange(valid);

        verify(valid).setLine(2, "5");
    }

    @Test
    void invalidPriceSendsPrefixedLiveMessageAndDoesNotCache() {
        this.messages.prefix("PX");
        this.messages.put(SignShopMessage.INVALID_PRICE, "bad-price");
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Location location = this.location(1, 64, 1);
        SignChangeEvent invalid = this.signChange(alice.asPlayer(), location,
            "[buy]", "Diamond", "5", "nope");

        this.listener.onSignChange(invalid);

        assertEquals(Collections.singletonList("PXbad-price"), alice.messages());
        verify(invalid, never()).setLine(anyInt(), anyString());

        SignChangeEvent valid = this.signChange(alice.asPlayer(), location,
            "[buy]", "Diamond", "5", "$10");
        this.listener.onSignChange(valid);

        verify(valid).setLine(3, "$10");
    }

    @Test
    void amountAndPriceStripNonDigitsBeforeParsing() {
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        SignChangeEvent event = this.signChange(alice.asPlayer(), this.location(1, 64, 1),
            "[buy]", "Diamond", "-5x", "$1,000");

        this.listener.onSignChange(event);

        verify(event).setLine(2, "5");
        verify(event).setLine(3, "$1000");
    }

    @Test
    void crowbarMaterialUsesCrowbarPortAndFixedName() {
        ItemStack crowbar = mock(ItemStack.class);
        this.items.crowbar(crowbar);
        FakePlayer alice = this.newPlayer("Alice");
        SignChangeEvent event = this.signChange(alice.asPlayer(), this.location(1, 64, 1),
            "[buy]", "cRoWbAr", "3", "$7");

        this.listener.onSignChange(event);

        verify(event).setLine(0, "&a[Buy]");
        verify(event).setLine(1, "Crowbar");
        verify(event).setLine(2, "3");
        verify(event).setLine(3, "$7");
        assertEquals(1, this.items.crowbarCalls());
        assertTrue(this.items.parseRequests().isEmpty());
    }

    @Test
    void longMaterialNameUsesTypeIdAndDurability() {
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(Material.DIAMOND);
        when(item.getTypeId()).thenReturn(264);
        when(item.getDurability()).thenReturn((short) 3);
        this.items.parsedItem("Gem", item);
        this.items.itemName(item, "LongMaterialName123");
        FakePlayer alice = this.newPlayer("Alice");
        SignChangeEvent event = this.signChange(alice.asPlayer(), this.location(1, 64, 1),
            "[buy]", "Gem", "1", "$5");

        this.listener.onSignChange(event);

        verify(event).setLine(1, "264:3");
    }

    @Test
    void cacheHitReusesCachedSignEvenWhenLinesChange() {
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Location location = this.location(1, 64, 1);
        this.create(alice.asPlayer(), location, "[buy]", "Diamond", "5", "$10");
        SignChangeEvent second = this.signChange(alice.asPlayer(), location,
            "[buy]", "Gold", "2", "$3");

        this.listener.onSignChange(second);

        verify(second).setLine(0, "&a[Buy]");
        verify(second).setLine(1, "Diamond");
        verify(second).setLine(2, "5");
        verify(second).setLine(3, "$10");
        assertEquals(Collections.singletonList("Diamond"), this.items.parseRequests());
    }

    @Test
    void blockBreakRemovesCacheOnlyForSignBlocks() {
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Location location = this.location(10, 64, 10);
        this.create(alice.asPlayer(), location, "[buy]", "Diamond", "5", "$10");

        Location equalLocation = this.location(10, 64, 10);
        this.listener.onBlockBreak(this.breakEvent(this.block(Material.STONE, equalLocation)));

        SignChangeEvent stillCached = this.signChange(alice.asPlayer(), location,
            "[buy]", "Gold", "2", "$3");
        this.listener.onSignChange(stillCached);
        verify(stillCached).setLine(1, "Diamond");
        assertEquals(1, this.items.parseRequests().size());

        this.listener.onBlockBreak(this.breakEvent(this.block(Material.WALL_SIGN, equalLocation)));

        this.registerGold();
        SignChangeEvent afterWallBreak = this.signChange(alice.asPlayer(), location,
            "[buy]", "Gold", "2", "$3");
        this.listener.onSignChange(afterWallBreak);
        verify(afterWallBreak).setLine(1, "Gold");
        assertEquals(2, this.items.parseRequests().size());

        this.listener.onBlockBreak(this.breakEvent(this.block(Material.SIGN_POST, this.location(10, 64, 10))));

        SignChangeEvent afterSignPostBreak = this.signChange(alice.asPlayer(), location,
            "[buy]", "Gold", "2", "$3");
        this.listener.onSignChange(afterSignPostBreak);
        verify(afterSignPostBreak).setLine(1, "Gold");
        assertEquals(3, this.items.parseRequests().size());
    }

    @Test
    void interactionRequiresExactLiveConfigLineZero() {
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        when(inventory.firstEmpty()).thenReturn(0);
        Location location = this.location(1, 64, 1);
        this.create(player, location, "[buy]", "Diamond", "5", "$10");

        Sign wrongCase = this.sign(location, new String[] {"&a[buy]", "Diamond", "5", "$10"});
        PlayerInteractEvent wrongCaseEvent = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, wrongCase));
        this.listener.onPlayerInteract(wrongCaseEvent);

        verify(wrongCaseEvent, never()).setUseInteractedBlock(Result.DENY);
        assertTrue(this.scheduler.tasks().isEmpty());

        this.settings.buySignLines(Arrays.asList("&b[Buy]", "<material>", "<amount>", "$<price>"));
        Sign oldLine = this.sign(location, new String[] {"&a[Buy]", "Diamond", "5", "$10"});
        PlayerInteractEvent oldLineEvent = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, oldLine));
        this.listener.onPlayerInteract(oldLineEvent);

        verify(oldLineEvent, never()).setUseInteractedBlock(Result.DENY);
        assertTrue(this.scheduler.tasks().isEmpty());

        Sign liveLine = this.sign(location, new String[] {"&b[Buy]", "Diamond", "5", "$10"});
        PlayerInteractEvent liveLineEvent = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, liveLine));
        this.listener.onPlayerInteract(liveLineEvent);

        verify(liveLineEvent).setUseInteractedBlock(Result.DENY);
        assertEquals(1, this.scheduler.tasks().size());
    }

    @Test
    void interactionIgnoresOtherActionsAndNonSignBlocks() {
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Location location = this.location(1, 64, 1);
        this.create(player, location, "[buy]", "Diamond", "5", "$10");
        Sign sign = this.sign(location, new String[] {"&a[Buy]", "Diamond", "5", "$10"});
        Block signBlock = this.signBlock(Material.WALL_SIGN, location, sign);

        PlayerInteractEvent leftClick = mock(PlayerInteractEvent.class);
        when(leftClick.getAction()).thenReturn(Action.LEFT_CLICK_BLOCK);
        when(leftClick.getClickedBlock()).thenReturn(signBlock);
        when(leftClick.getPlayer()).thenReturn(player);
        this.listener.onPlayerInteract(leftClick);

        verify(leftClick, never()).setUseInteractedBlock(Result.DENY);

        PlayerInteractEvent stoneEvent = this.interactEvent(player, this.block(Material.STONE, location));
        this.listener.onPlayerInteract(stoneEvent);

        verify(stoneEvent, never()).setUseInteractedBlock(Result.DENY);
        assertTrue(this.scheduler.tasks().isEmpty());
    }

    @Test
    void buySuccessChargesSendsBoughtAddsItemUpdatesInventoryAndSchedulesAsyncRefresh() {
        Location location = this.location(1, 64, 1);
        ItemStack diamond = this.registerDiamond();
        ItemStack purchased = mock(ItemStack.class);
        this.items.withAmountResult(purchased);
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        this.economy.putBalance(player, 100);
        when(inventory.firstEmpty()).thenReturn(0);
        this.create(player, location, "[buy]", "Diamond", "5", "$10");

        String[] lines = new String[] {"&a[Buy]", "Diamond", "5", "$10"};
        Sign sign = this.sign(location, lines);
        PlayerInteractEvent event = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, sign));

        this.listener.onPlayerInteract(event);

        verify(event).setUseInteractedBlock(Result.DENY);
        assertEquals(1, this.scheduler.tasks().size());
        assertEquals(40L, this.scheduler.lastTask().delayTicks());
        assertEquals(Arrays.asList("get:Alice", "remove:Alice:10"), this.economy.calls());
        assertEquals(90, this.economy.balanceOf(player));
        assertEquals(1, this.items.withAmountCalls().size());
        assertSame(diamond, this.items.withAmountCalls().get(0).item);
        assertEquals(5, this.items.withAmountCalls().get(0).amount);
        verify(inventory).addItem(purchased);
        verify(player).updateInventory();

        List<String[]> sent = this.signChanges(player, location);
        assertEquals(1, sent.size());
        assertArrayEquals(new String[] {"bought", "Diamond", "5", "$10"}, sent.get(0));

        lines[2] = "7";
        this.scheduler.lastTask().run();

        sent = this.signChanges(player, location);
        assertEquals(2, sent.size());
        assertArrayEquals(new String[] {"&a[Buy]", "Diamond", "7", "$10"}, sent.get(1));
    }

    @Test
    void buyNoSpaceSendsMessageAndSchedulesWithoutCharging() {
        Location location = this.location(1, 64, 1);
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        this.economy.putBalance(player, 100);
        when(inventory.firstEmpty()).thenReturn(-1);
        this.create(player, location, "[buy]", "Diamond", "5", "$10");

        Sign sign = this.sign(location, new String[] {"&a[Buy]", "Diamond", "5", "$10"});
        PlayerInteractEvent event = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, sign));
        this.listener.onPlayerInteract(event);

        verify(event).setUseInteractedBlock(Result.DENY);
        assertEquals(1, this.scheduler.tasks().size());
        assertEquals(40L, this.scheduler.lastTask().delayTicks());
        assertTrue(this.economy.calls().isEmpty());
        assertEquals(100, this.economy.balanceOf(player));
        assertTrue(this.items.withAmountCalls().isEmpty());
        verify(player, never()).updateInventory();

        List<String[]> sent = this.signChanges(player, location);
        assertEquals(1, sent.size());
        assertArrayEquals(new String[] {"no-space", "Diamond", "5", "$10"}, sent.get(0));
    }

    @Test
    void buyCannotAffordSendsMessageAndSchedulesWithoutCharging() {
        Location location = this.location(1, 64, 1);
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        this.economy.putBalance(player, 5);
        when(inventory.firstEmpty()).thenReturn(0);
        this.create(player, location, "[buy]", "Diamond", "5", "$10");

        Sign sign = this.sign(location, new String[] {"&a[Buy]", "Diamond", "5", "$10"});
        PlayerInteractEvent event = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, sign));
        this.listener.onPlayerInteract(event);

        verify(event).setUseInteractedBlock(Result.DENY);
        assertEquals(1, this.scheduler.tasks().size());
        assertEquals(40L, this.scheduler.lastTask().delayTicks());
        assertEquals(Collections.singletonList("get:Alice"), this.economy.calls());
        assertEquals(5, this.economy.balanceOf(player));
        assertTrue(this.items.withAmountCalls().isEmpty());
        verify(player, never()).updateInventory();

        List<String[]> sent = this.signChanges(player, location);
        assertEquals(1, sent.size());
        assertArrayEquals(new String[] {"cannot-afford", "Diamond", "5", "$10"}, sent.get(0));
    }

    @Test
    void buyZeroAmountAndZeroPriceAreAccepted() {
        Location location = this.location(1, 64, 1);
        ItemStack diamond = this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        when(inventory.firstEmpty()).thenReturn(0);
        this.create(player, location, "[buy]", "Diamond", "0", "$0");

        Sign sign = this.sign(location, new String[] {"&a[Buy]", "Diamond", "0", "$0"});
        PlayerInteractEvent event = this.interactEvent(player,
            this.signBlock(Material.SIGN_POST, location, sign));
        this.listener.onPlayerInteract(event);

        verify(event).setUseInteractedBlock(Result.DENY);
        assertEquals(Arrays.asList("get:Alice", "remove:Alice:0"), this.economy.calls());
        assertEquals(1, this.items.withAmountCalls().size());
        assertSame(diamond, this.items.withAmountCalls().get(0).item);
        assertEquals(0, this.items.withAmountCalls().get(0).amount);
        verify(inventory).addItem(diamond);
        verify(player).updateInventory();
        List<String[]> sent = this.signChanges(player, location);
        assertEquals(1, sent.size());
        assertArrayEquals(new String[] {"bought", "Diamond", "0", "$0"}, sent.get(0));
    }

    @Test
    void sellFullPaysProratedPriceAndRemovesCappedAmount() {
        Location location = this.location(1, 64, 1);
        ItemStack diamond = this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        when(inventory.contains(Material.DIAMOND)).thenReturn(true);
        this.items.amountResult(50);
        this.create(player, location, "[sell]", "Diamond", "10", "$100");

        Sign sign = this.sign(location, new String[] {"&c[Sell]", "Diamond", "10", "$100"});
        PlayerInteractEvent event = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, sign));
        this.listener.onPlayerInteract(event);

        verify(event).setUseInteractedBlock(Result.DENY);
        assertEquals(1, this.scheduler.tasks().size());
        assertEquals(40L, this.scheduler.lastTask().delayTicks());
        assertEquals(Collections.singletonList("add:Alice:100"), this.economy.calls());
        assertEquals(1, this.items.amountCalls().size());
        assertSame(player, this.items.amountCalls().get(0).player);
        assertSame(diamond, this.items.amountCalls().get(0).item);
        assertEquals(1, this.items.removals().size());
        assertSame(inventory, this.items.removals().get(0).inventory);
        assertSame(diamond, this.items.removals().get(0).item);
        assertEquals(10, this.items.removals().get(0).amount);
        verify(player).updateInventory();

        List<String[]> sent = this.signChanges(player, location);
        assertEquals(1, sent.size());
        assertArrayEquals(new String[] {"sold", "Diamond", "10", "$100"}, sent.get(0));
    }

    @Test
    void sellPartialPaysProratedPriceAndRemovesPartialAmount() {
        Location location = this.location(1, 64, 1);
        ItemStack diamond = this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        when(inventory.contains(Material.DIAMOND)).thenReturn(true);
        this.items.amountResult(3);
        this.create(player, location, "[sell]", "Diamond", "10", "$100");

        Sign sign = this.sign(location, new String[] {"&c[Sell]", "Diamond", "10", "$100"});
        PlayerInteractEvent event = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, sign));
        this.listener.onPlayerInteract(event);

        assertEquals(Collections.singletonList("add:Alice:30"), this.economy.calls());
        assertEquals(1, this.items.removals().size());
        assertSame(diamond, this.items.removals().get(0).item);
        assertEquals(3, this.items.removals().get(0).amount);
        verify(player).updateInventory();
    }

    @Test
    void sellFractionalPriceTruncatesToInt() {
        Location location = this.location(1, 64, 1);
        ItemStack diamond = this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        when(inventory.contains(Material.DIAMOND)).thenReturn(true);
        this.items.amountResult(1);
        this.create(player, location, "[sell]", "Diamond", "3", "$10");

        Sign sign = this.sign(location, new String[] {"&c[Sell]", "Diamond", "3", "$10"});
        PlayerInteractEvent event = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, sign));
        this.listener.onPlayerInteract(event);

        assertEquals(Collections.singletonList("add:Alice:3"), this.economy.calls());
        assertEquals(1, this.items.removals().size());
        assertSame(diamond, this.items.removals().get(0).item);
        assertEquals(1, this.items.removals().get(0).amount);
    }

    @Test
    void sellNotCarryingSendsMessageWithoutChangingBalanceOrItems() {
        Location location = this.location(1, 64, 1);
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        when(inventory.contains(Material.DIAMOND)).thenReturn(false);
        this.items.amountResult(5);
        this.create(player, location, "[sell]", "Diamond", "10", "$100");

        Sign sign = this.sign(location, new String[] {"&c[Sell]", "Diamond", "10", "$100"});
        PlayerInteractEvent event = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, sign));
        this.listener.onPlayerInteract(event);

        verify(event).setUseInteractedBlock(Result.DENY);
        assertEquals(1, this.scheduler.tasks().size());
        assertEquals(40L, this.scheduler.lastTask().delayTicks());
        assertTrue(this.economy.calls().isEmpty());
        assertTrue(this.items.amountCalls().isEmpty());
        assertTrue(this.items.removals().isEmpty());
        verify(player, never()).updateInventory();

        List<String[]> sent = this.signChanges(player, location);
        assertEquals(1, sent.size());
        assertArrayEquals(new String[] {"not-carrying", "Diamond", "10", "$100"}, sent.get(0));
    }

    @Test
    void sellZeroAmountProducesZeroPriceAndRemovesZeroItems() {
        Location location = this.location(1, 64, 1);
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        when(inventory.contains(Material.DIAMOND)).thenReturn(true);
        this.items.amountResult(5);
        this.create(player, location, "[sell]", "Diamond", "0", "$10");

        Sign sign = this.sign(location, new String[] {"&c[Sell]", "Diamond", "0", "$10"});
        PlayerInteractEvent event = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, sign));
        this.listener.onPlayerInteract(event);

        verify(event).setUseInteractedBlock(Result.DENY);
        assertEquals(Collections.singletonList("add:Alice:0"), this.economy.calls());
        assertEquals(1, this.items.removals().size());
        assertEquals(0, this.items.removals().get(0).amount);
        verify(player).updateInventory();

        List<String[]> sent = this.signChanges(player, location);
        assertEquals(1, sent.size());
        assertArrayEquals(new String[] {"sold", "Diamond", "0", "$10"}, sent.get(0));
    }

    @Test
    void interactionReplacesAndCancelsTaskForSamePlayerAndSign() {
        Location firstLocation = this.location(1, 64, 1);
        Location secondLocation = this.location(2, 64, 1);
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        when(inventory.firstEmpty()).thenReturn(-1);
        this.create(player, firstLocation, "[buy]", "Diamond", "5", "$10");
        this.create(player, secondLocation, "[buy]", "Diamond", "5", "$10");
        Sign firstSign = this.sign(firstLocation, new String[] {"&a[Buy]", "Diamond", "5", "$10"});
        Sign secondSign = this.sign(secondLocation, new String[] {"&a[Buy]", "Diamond", "5", "$10"});

        this.listener.onPlayerInteract(this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, firstLocation, firstSign)));
        this.listener.onPlayerInteract(this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, firstLocation, firstSign)));
        this.listener.onPlayerInteract(this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, secondLocation, secondSign)));
        this.listener.onPlayerInteract(this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, secondLocation, secondSign)));

        FakePlayer bob = this.newPlayer("Bob");
        when(bob.asPlayer().getInventory().firstEmpty()).thenReturn(-1);
        this.listener.onPlayerInteract(this.interactEvent(bob.asPlayer(),
            this.signBlock(Material.WALL_SIGN, firstLocation, firstSign)));
        this.listener.onPlayerInteract(this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, firstLocation, firstSign)));

        assertEquals(6, this.scheduler.tasks().size());
        for (int i = 0; i < 6; i++) {
            assertEquals(40L, this.scheduler.task(i).delayTicks());
        }
        assertEquals(1, this.scheduler.task(0).cancelCalls());
        assertEquals(1, this.scheduler.task(1).cancelCalls());
        assertEquals(1, this.scheduler.task(2).cancelCalls());
        assertEquals(0, this.scheduler.task(3).cancelCalls());
        assertEquals(0, this.scheduler.task(4).cancelCalls());
        assertEquals(0, this.scheduler.task(5).cancelCalls());
    }

    @Test
    void stopClearsCacheAndTasksWithoutCancellingPendingTask() {
        Location location = this.location(1, 64, 1);
        this.registerDiamond();
        FakePlayer alice = this.newPlayer("Alice");
        Player player = alice.asPlayer();
        Inventory inventory = player.getInventory();
        this.economy.putBalance(player, 100);
        when(inventory.firstEmpty()).thenReturn(0);
        this.create(player, location, "[buy]", "Diamond", "5", "$10");
        String[] lines = new String[] {"&a[Buy]", "Diamond", "5", "$10"};
        Sign sign = this.sign(location, lines);
        PlayerInteractEvent firstEvent = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, sign));
        this.listener.onPlayerInteract(firstEvent);
        assertEquals(1, this.scheduler.tasks().size());
        assertEquals(0, this.scheduler.task(0).cancelCalls());

        this.service.stop();

        assertEquals(0, this.scheduler.task(0).cancelCalls());
        PlayerInteractEvent secondEvent = this.interactEvent(player,
            this.signBlock(Material.WALL_SIGN, location, sign));
        this.listener.onPlayerInteract(secondEvent);

        assertEquals(2, this.scheduler.tasks().size());
        assertEquals(0, this.scheduler.task(0).cancelCalls());
        assertEquals(0, this.scheduler.task(1).cancelCalls());
        assertEquals(2, this.items.parseRequests().size());
    }

    @Test
    void listenerHandlersIgnoreCancelledEvents() throws NoSuchMethodException {
        this.assertHandler(SignShopListener.class.getMethod("onBlockBreak", BlockBreakEvent.class));
        this.assertHandler(SignShopListener.class.getMethod("onSignChange", SignChangeEvent.class));
        this.assertHandler(SignShopListener.class.getMethod("onPlayerInteract", PlayerInteractEvent.class));
    }

    private void assertHandler(Method method) {
        EventHandler handler = method.getAnnotation(EventHandler.class);
        assertNotNull(handler);
        assertTrue(handler.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, handler.priority());
    }

    private Location location(int x, int y, int z) {
        return new Location(null, x, y, z);
    }

    private FakePlayer newPlayer(String name) {
        FakePlayer player = new FakePlayer(name);
        player.permission("lazarus.economy.sign.create");
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(player.asPlayer().getInventory()).thenReturn(inventory);
        return player;
    }

    private ItemStack registerDiamond() {
        return this.registerItem("Diamond", Material.DIAMOND, 264, "Diamond");
    }

    private ItemStack registerGold() {
        return this.registerItem("Gold", Material.GOLD_INGOT, 266, "Gold");
    }

    private ItemStack registerItem(String key, Material type, int typeId, String name) {
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(type);
        when(item.getTypeId()).thenReturn(typeId);
        when(item.getDurability()).thenReturn((short) 0);
        this.items.parsedItem(key, item);
        this.items.itemName(item, name);
        return item;
    }

    private Sign sign(Location location, String[] lines) {
        Sign sign = mock(Sign.class);
        when(sign.getLocation()).thenReturn(location);
        when(sign.getLines()).thenReturn(lines);
        when(sign.getLine(anyInt())).thenAnswer(invocation -> lines[(Integer) invocation.getArgument(0)]);
        return sign;
    }

    private Block block(Material type, Location location) {
        Block block = mock(Block.class);
        when(block.getType()).thenReturn(type);
        when(block.getLocation()).thenReturn(location);
        return block;
    }

    private Block signBlock(Material type, Location location, Sign sign) {
        Block block = this.block(type, location);
        when(block.getState()).thenReturn(sign);
        return block;
    }

    private SignChangeEvent signChange(Player player, Location location, String... lines) {
        SignChangeEvent event = mock(SignChangeEvent.class);
        Block block = mock(Block.class);
        when(block.getLocation()).thenReturn(location);
        when(event.getPlayer()).thenReturn(player);
        when(event.getLines()).thenReturn(lines);
        when(event.getBlock()).thenReturn(block);
        return event;
    }

    private PlayerInteractEvent interactEvent(Player player, Block block) {
        PlayerInteractEvent event = mock(PlayerInteractEvent.class);
        when(event.getAction()).thenReturn(Action.RIGHT_CLICK_BLOCK);
        when(event.getClickedBlock()).thenReturn(block);
        when(event.getPlayer()).thenReturn(player);
        return event;
    }

    private BlockBreakEvent breakEvent(Block block) {
        BlockBreakEvent event = mock(BlockBreakEvent.class);
        when(event.getBlock()).thenReturn(block);
        return event;
    }

    private void create(Player player, Location location, String... lines) {
        this.listener.onSignChange(this.signChange(player, location, lines));
    }

    private List<String[]> signChanges(Player player, Location location) {
        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(player, atLeastOnce()).sendSignChange(same(location), captor.capture());
        return captor.getAllValues();
    }
}
