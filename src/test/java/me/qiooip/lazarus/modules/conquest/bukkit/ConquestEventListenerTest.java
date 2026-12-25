package me.qiooip.lazarus.modules.conquest.bukkit;

import me.qiooip.lazarus.games.conquest.event.ConquestCappedEvent;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestFactions;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestSettings;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestSigns;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConquestEventListenerTest {

    private FakeConquestFactions factions;
    private FakeConquestSettings settings;
    private FakeConquestSigns signs;
    private ConquestEventListener listener;

    @BeforeEach
    void setUp() {
        this.factions = new FakeConquestFactions();
        this.settings = new FakeConquestSettings();
        this.signs = new FakeConquestSigns();
        this.listener = new ConquestEventListener(this.factions, this.settings, this.signs);
    }

    private ConquestCappedEvent cappedEvent(Player capper, LootData loot) {
        ConquestCappedEvent event = mock(ConquestCappedEvent.class);
        when(event.getCapper()).thenReturn(capper);
        when(event.getLoot()).thenReturn(loot);
        return event;
    }

    @Test
    void cappedRewardsLootAndFactionPointsAndAddsSign() {
        Player capper = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        World world = mock(World.class);
        Location location = mock(Location.class);
        when(capper.getInventory()).thenReturn(inventory);
        when(capper.getWorld()).thenReturn(world);
        when(capper.getLocation()).thenReturn(location);
        when(inventory.firstEmpty()).thenReturn(0);
        LootData loot = mock(LootData.class);
        ItemStack sign = mock(ItemStack.class);
        this.signs.capSign = sign;
        this.factions.rewardName = "Faction";

        this.listener.onConquestCapped(this.cappedEvent(capper, loot));

        verify(loot).handleRewards(capper);
        assertEquals(Collections.singletonList(capper), this.factions.rewardPlayers);
        assertEquals(Collections.singletonList(100), this.factions.rewardPoints);
        verify(inventory).addItem(sign);
        verify(world, never()).dropItemNaturally(any(Location.class), any(ItemStack.class));
        assertEquals(Collections.singletonList(capper), this.signs.capCappers);
        assertEquals(Collections.singletonList("Faction"), this.signs.capFactions);
    }

    @Test
    void cappedDropsSignWhenInventoryFull() {
        Player capper = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        World world = mock(World.class);
        Location location = mock(Location.class);
        when(capper.getInventory()).thenReturn(inventory);
        when(capper.getWorld()).thenReturn(world);
        when(capper.getLocation()).thenReturn(location);
        when(inventory.firstEmpty()).thenReturn(-1);
        LootData loot = mock(LootData.class);
        ItemStack sign = mock(ItemStack.class);
        this.signs.capSign = sign;

        this.listener.onConquestCapped(this.cappedEvent(capper, loot));

        verify(world).dropItemNaturally(location, sign);
        assertEquals(Collections.singletonList(capper), this.factions.rewardPlayers);
        assertEquals(Collections.singletonList("Faction"), this.signs.capFactions);
    }

    @Test
    void cappedSkipsSignWhenDisabledButStillRewardsAndNullLootFailsFirst() {
        this.settings.cappedSignEnabled = false;
        Player capper = mock(Player.class);
        LootData loot = mock(LootData.class);

        this.listener.onConquestCapped(this.cappedEvent(capper, loot));

        verify(loot).handleRewards(capper);
        assertEquals(Collections.singletonList(capper), this.factions.rewardPlayers);
        assertTrue(this.signs.capCappers.isEmpty());

        ConquestCappedEvent nullLoot = this.cappedEvent(capper, null);
        assertThrows(NullPointerException.class, () -> this.listener.onConquestCapped(nullLoot));
        assertEquals(1, this.factions.rewardPlayers.size());
    }

    @Test
    void signChangeCancelsOnlyMatchingConquestSignAndPinsOneLineBug() {
        Block block = mock(Block.class);
        Sign sign = mock(Sign.class);
        when(block.getType()).thenReturn(Material.WALL_SIGN);
        when(block.getState()).thenReturn(sign);
        when(sign.getLines()).thenReturn(new String[]{"", "capped by", "third", "fourth"});
        SignChangeEvent matching = new SignChangeEvent(block, mock(Player.class),
            new String[]{"zero", "one", "two", "three"});

        this.listener.onSignChange(matching);

        assertTrue(matching.isCancelled());

        when(sign.getLines()).thenReturn(new String[]{"", "other", "third", "fourth"});
        SignChangeEvent other = new SignChangeEvent(block, mock(Player.class),
            new String[]{"zero", "one", "two", "three"});
        this.listener.onSignChange(other);
        assertFalse(other.isCancelled());

        when(sign.getLines()).thenReturn(new String[0]);
        SignChangeEvent empty = new SignChangeEvent(block, mock(Player.class),
            new String[]{"zero", "one", "two", "three"});
        this.listener.onSignChange(empty);
        assertFalse(empty.isCancelled());

        when(sign.getLines()).thenReturn(new String[]{"capped by"});
        SignChangeEvent oneLine = new SignChangeEvent(block, mock(Player.class),
            new String[]{"zero", "one", "two", "three"});
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> this.listener.onSignChange(oneLine));
    }

    @Test
    void blockBreakCancelsDropsSignAndRemovesBlockOnlyForMatchingSigns() {
        Block block = mock(Block.class);
        Sign sign = mock(Sign.class);
        World world = mock(World.class);
        Location location = mock(Location.class);
        ItemStack dropped = mock(ItemStack.class);
        String[] lines = {"", "capped by", "third", "fourth"};
        when(block.getType()).thenReturn(Material.WALL_SIGN);
        when(block.getState()).thenReturn(sign);
        when(sign.getLines()).thenReturn(lines);
        when(block.getWorld()).thenReturn(world);
        when(block.getLocation()).thenReturn(location);
        this.signs.signItem = dropped;
        BlockBreakEvent matching = new BlockBreakEvent(block, mock(Player.class));

        this.listener.onBlockBreak(matching);

        assertTrue(matching.isCancelled());
        verify(world).dropItemNaturally(location, dropped);
        verify(block).setType(Material.AIR);
        assertEquals(Collections.singletonList(Arrays.asList(lines)), this.signs.signLines);

        when(sign.getLines()).thenReturn(new String[]{"", "not capped", "third", "fourth"});
        BlockBreakEvent other = new BlockBreakEvent(block, mock(Player.class));
        this.listener.onBlockBreak(other);
        assertFalse(other.isCancelled());
    }

    @Test
    void blockPlaceCopiesFourLoreLinesUpdatesSignAndClosesInventory() {
        Block block = mock(Block.class);
        Sign sign = mock(Sign.class);
        when(block.getType()).thenReturn(Material.SIGN_POST);
        when(block.getState()).thenReturn(sign);
        Player player = mock(Player.class);
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        List<String> lore = Arrays.asList("L1", "L2", "L3", "L4", "L5");
        when(player.getItemInHand()).thenReturn(item);
        when(item.hasItemMeta()).thenReturn(true);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.hasDisplayName()).thenReturn(true);
        when(meta.getDisplayName()).thenReturn("conquest cap sign");
        when(meta.hasLore()).thenReturn(true);
        when(meta.getLore()).thenReturn(lore);
        BlockPlaceEvent event = placeEvent(block, item, player);

        this.listener.onBlockPlace(event);

        verify(sign).setLine(0, "L1");
        verify(sign).setLine(1, "L2");
        verify(sign).setLine(2, "L3");
        verify(sign).setLine(3, "L4");
        verify(sign).update();
        verify(player).closeInventory();
    }

    @Test
    void blockPlaceIgnoresNonSignsAndInvalidItemsAndShortLoreThrows() {
        Block stone = mock(Block.class);
        when(stone.getType()).thenReturn(Material.STONE);
        Player stonePlayer = mock(Player.class);
        BlockPlaceEvent stoneEvent = placeEvent(stone, mock(ItemStack.class), stonePlayer);
        this.listener.onBlockPlace(stoneEvent);
        verify(stonePlayer, never()).getItemInHand();

        Block block = mock(Block.class);
        when(block.getType()).thenReturn(Material.WALL_SIGN);
        Player player = mock(Player.class);
        ItemStack item = mock(ItemStack.class);
        when(player.getItemInHand()).thenReturn(item);
        when(item.hasItemMeta()).thenReturn(true);
        ItemMeta meta = mock(ItemMeta.class);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.hasDisplayName()).thenReturn(true);
        when(meta.getDisplayName()).thenReturn("other");
        when(meta.hasLore()).thenReturn(true);
        BlockPlaceEvent otherName = placeEvent(block, item, player);
        this.listener.onBlockPlace(otherName);
        verify(player, never()).closeInventory();

        when(meta.getDisplayName()).thenReturn("Conquest Cap Sign");
        when(meta.getLore()).thenReturn(Arrays.asList("only", "two"));
        when(block.getState()).thenReturn(mock(Sign.class));
        BlockPlaceEvent shortLore = placeEvent(block, item, player);
        assertThrows(IndexOutOfBoundsException.class, () -> this.listener.onBlockPlace(shortLore));
    }

    private static BlockPlaceEvent placeEvent(Block block, ItemStack item, Player player) {
        return new BlockPlaceEvent(block, mock(BlockState.class), mock(Block.class), item, player, true);
    }
}
