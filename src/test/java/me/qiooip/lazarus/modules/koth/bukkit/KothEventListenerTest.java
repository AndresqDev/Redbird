package me.qiooip.lazarus.modules.koth.bukkit;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.event.KothCappedEvent;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.koth.support.FakeKothFactions;
import me.qiooip.lazarus.modules.koth.support.FakeKothSettings;
import me.qiooip.lazarus.modules.koth.support.FakeKothSigns;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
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

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KothEventListenerTest {

    private FakeKothFactions factions;
    private FakeKothSettings settings;
    private FakeKothSigns signs;
    private KothEventListener listener;

    @BeforeEach
    void setUp() {
        this.factions = new FakeKothFactions();
        this.settings = new FakeKothSettings();
        this.signs = new FakeKothSigns();
        this.listener = new KothEventListener(this.factions, this.settings, this.signs);
    }

    private KothData koth(LootData loot, int points) {
        KothData koth = mock(KothData.class);
        when(koth.getLoot()).thenReturn(loot);
        when(koth.getFactionPoints()).thenReturn(points);
        return koth;
    }

    @Test
    void cappedRewardsLootFactionPointsAndAddsSignWhenInventoryHasSpace() {
        Player capper = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        World world = mock(World.class);
        Location location = mock(Location.class);
        when(capper.getInventory()).thenReturn(inventory);
        when(capper.getWorld()).thenReturn(world);
        when(capper.getLocation()).thenReturn(location);
        when(inventory.firstEmpty()).thenReturn(0);
        LootData loot = mock(LootData.class);
        KothData koth = this.koth(loot, 25);
        KothCappedEvent event = mock(KothCappedEvent.class);
        when(event.getCapper()).thenReturn(capper);
        when(event.getKoth()).thenReturn(koth);
        ItemStack sign = mock(ItemStack.class);
        this.signs.capSign = sign;

        this.listener.onKothCapped(event);

        verify(loot).handleRewards(capper);
        verify(inventory).addItem(sign);
        verify(world, never()).dropItemNaturally(any(Location.class), any(ItemStack.class));
        org.junit.jupiter.api.Assertions.assertTrue(this.signs.signLines.isEmpty());
        org.junit.jupiter.api.Assertions.assertEquals(Collections.singletonList(capper),
            this.factions.rewardedPlayers);
        org.junit.jupiter.api.Assertions.assertEquals(Collections.singletonList(25),
            this.factions.rewardedPoints);
        org.junit.jupiter.api.Assertions.assertEquals(Collections.singletonList(capper),
            this.signs.capCappers);
        org.junit.jupiter.api.Assertions.assertEquals(Collections.singletonList(koth), this.signs.capKoths);
    }

    @Test
    void cappedDropsSignNaturallyWhenInventoryIsFull() {
        Player capper = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        World world = mock(World.class);
        Location location = mock(Location.class);
        when(capper.getInventory()).thenReturn(inventory);
        when(capper.getWorld()).thenReturn(world);
        when(capper.getLocation()).thenReturn(location);
        when(inventory.firstEmpty()).thenReturn(-1);
        KothData koth = this.koth(mock(LootData.class), 5);
        KothCappedEvent event = mock(KothCappedEvent.class);
        when(event.getCapper()).thenReturn(capper);
        when(event.getKoth()).thenReturn(koth);
        ItemStack sign = mock(ItemStack.class);
        this.signs.capSign = sign;

        this.listener.onKothCapped(event);

        verify(world).dropItemNaturally(location, sign);
        org.junit.jupiter.api.Assertions.assertEquals(Collections.singletonList(capper),
            this.signs.capCappers);
    }

    @Test
    void cappedSkipsSignWhenDisabledButStillRewards() {
        this.settings.cappedSignEnabled = false;
        Player capper = mock(Player.class);
        LootData loot = mock(LootData.class);
        KothData koth = this.koth(loot, 9);
        KothCappedEvent event = mock(KothCappedEvent.class);
        when(event.getCapper()).thenReturn(capper);
        when(event.getKoth()).thenReturn(koth);

        this.listener.onKothCapped(event);

        verify(loot).handleRewards(capper);
        org.junit.jupiter.api.Assertions.assertEquals(Collections.singletonList(capper),
            this.factions.rewardedPlayers);
        org.junit.jupiter.api.Assertions.assertTrue(this.signs.capCappers.isEmpty());
        verify(capper, never()).getInventory();
    }

    @Test
    void cappedWithNullLootThrowsLegacyNullPointerExceptionBeforeFactionReward() {
        Player capper = mock(Player.class);
        KothData koth = this.koth(null, 9);
        KothCappedEvent event = mock(KothCappedEvent.class);
        when(event.getCapper()).thenReturn(capper);
        when(event.getKoth()).thenReturn(koth);

        assertThrows(NullPointerException.class, () -> this.listener.onKothCapped(event));

        org.junit.jupiter.api.Assertions.assertTrue(this.factions.rewardedPlayers.isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(this.signs.capCappers.isEmpty());
    }

    @Test
    void signChangeCancelsOnlyMatchingCappedSign() {
        Block block = mock(Block.class);
        Sign sign = mock(Sign.class);
        when(block.getType()).thenReturn(Material.WALL_SIGN);
        when(block.getState()).thenReturn(sign);
        when(sign.getLines()).thenReturn(new String[]{"", "capped by", "third", "fourth"});
        SignChangeEvent matching = new SignChangeEvent(block, mock(Player.class),
            new String[]{"zero", "one", "two", "three"});

        this.listener.onSignChange(matching);

        org.junit.jupiter.api.Assertions.assertTrue(matching.isCancelled());

        when(block.getType()).thenReturn(Material.SIGN_POST);
        when(sign.getLines()).thenReturn(new String[]{"", "other", "third", "fourth"});
        SignChangeEvent other = new SignChangeEvent(block, mock(Player.class),
            new String[]{"zero", "one", "two", "three"});

        this.listener.onSignChange(other);

        org.junit.jupiter.api.Assertions.assertFalse(other.isCancelled());

        when(sign.getLines()).thenReturn(new String[0]);
        SignChangeEvent empty = new SignChangeEvent(block, mock(Player.class),
            new String[]{"zero", "one", "two", "three"});

        this.listener.onSignChange(empty);

        org.junit.jupiter.api.Assertions.assertFalse(empty.isCancelled());

        when(sign.getLines()).thenReturn(new String[]{"capped by"});
        SignChangeEvent oneLine = new SignChangeEvent(block, mock(Player.class),
            new String[]{"zero", "one", "two", "three"});

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> this.listener.onSignChange(oneLine));
    }

    @Test
    void blockBreakCancelsDropsRecreatedSignItemAndRemovesBlock() {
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
        BlockBreakEvent event = new BlockBreakEvent(block, mock(Player.class));

        this.listener.onBlockBreak(event);

        org.junit.jupiter.api.Assertions.assertTrue(event.isCancelled());
        verify(world).dropItemNaturally(location, dropped);
        verify(block).setType(Material.AIR);
        org.junit.jupiter.api.Assertions.assertEquals(Collections.singletonList(Arrays.asList(lines)),
            this.signs.signLines);
    }

    @Test
    void blockBreakIgnoresOtherBlocksAndNonMatchingSigns() {
        Block stone = mock(Block.class);
        when(stone.getType()).thenReturn(Material.STONE);
        BlockBreakEvent stoneEvent = new BlockBreakEvent(stone, mock(Player.class));

        this.listener.onBlockBreak(stoneEvent);

        org.junit.jupiter.api.Assertions.assertFalse(stoneEvent.isCancelled());
        verify(stone, never()).setType(any(Material.class));

        Block signBlock = mock(Block.class);
        Sign sign = mock(Sign.class);
        when(signBlock.getType()).thenReturn(Material.WALL_SIGN);
        when(signBlock.getState()).thenReturn(sign);
        when(sign.getLines()).thenReturn(new String[]{"", "not capped", "third", "fourth"});
        BlockBreakEvent signEvent = new BlockBreakEvent(signBlock, mock(Player.class));

        this.listener.onBlockBreak(signEvent);

        org.junit.jupiter.api.Assertions.assertFalse(signEvent.isCancelled());
        verify(signBlock, never()).setType(Material.AIR);
        org.junit.jupiter.api.Assertions.assertTrue(this.signs.signLines.isEmpty());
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
        when(meta.getDisplayName()).thenReturn("capped sign");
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
    void blockPlaceIgnoresNonSignsMissingMetaNameOrLore() {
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
        when(item.hasItemMeta()).thenReturn(false);
        BlockPlaceEvent noMeta = placeEvent(block, item, player);

        this.listener.onBlockPlace(noMeta);

        verify(player, never()).closeInventory();

        ItemMeta meta = mock(ItemMeta.class);
        when(item.hasItemMeta()).thenReturn(true);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.hasDisplayName()).thenReturn(true);
        when(meta.getDisplayName()).thenReturn("other");
        when(meta.hasLore()).thenReturn(true);
        BlockPlaceEvent otherName = placeEvent(block, item, player);

        this.listener.onBlockPlace(otherName);

        verify(player, never()).closeInventory();
    }

    @Test
    void blockPlaceWithShortLoreThrowsLegacyIndexOutOfBounds() {
        Block block = mock(Block.class);
        Sign sign = mock(Sign.class);
        when(block.getType()).thenReturn(Material.SIGN_POST);
        when(block.getState()).thenReturn(sign);
        Player player = mock(Player.class);
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(player.getItemInHand()).thenReturn(item);
        when(item.hasItemMeta()).thenReturn(true);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.hasDisplayName()).thenReturn(true);
        when(meta.getDisplayName()).thenReturn("capped sign");
        when(meta.hasLore()).thenReturn(true);
        when(meta.getLore()).thenReturn(Arrays.asList("only", "two"));
        BlockPlaceEvent event = placeEvent(block, item, player);

        assertThrows(IndexOutOfBoundsException.class, () -> this.listener.onBlockPlace(event));
    }

    private static BlockPlaceEvent placeEvent(Block block, ItemStack item, Player player) {
        return new BlockPlaceEvent(block, mock(org.bukkit.block.BlockState.class), mock(Block.class),
            item, player, true);
    }
}
