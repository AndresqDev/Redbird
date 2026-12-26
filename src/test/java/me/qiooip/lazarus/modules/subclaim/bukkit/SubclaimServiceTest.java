package me.qiooip.lazarus.modules.subclaim.bukkit;

import me.qiooip.lazarus.modules.subclaim.api.SubclaimRole;
import me.qiooip.lazarus.modules.subclaim.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.subclaim.support.FakeSubclaimEotw;
import me.qiooip.lazarus.modules.subclaim.support.FakeSubclaimFactions;
import me.qiooip.lazarus.modules.subclaim.support.FakeSubclaimMessages;
import me.qiooip.lazarus.modules.subclaim.support.FakeSubclaimSettings;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.DoubleChest;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.material.Attachable;
import org.bukkit.material.MaterialData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SubclaimServiceTest {

    private FakeSubclaimSettings settings;
    private FakeSubclaimFactions factions;
    private FakeSubclaimEotw eotw;
    private FakeSubclaimMessages messages;
    private FakeListenerRegistrar listeners;
    private SubclaimService service;
    private Player leader;
    private Player captain;
    private Player member;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSubclaimSettings();
        this.factions = new FakeSubclaimFactions();
        this.eotw = new FakeSubclaimEotw();
        this.messages = new FakeSubclaimMessages();
        this.listeners = new FakeListenerRegistrar();
        this.service = new SubclaimService(this.settings, this.factions, this.eotw,
            this.messages, this.listeners);
        this.leader = this.player("Leader", SubclaimRole.LEADER);
        this.captain = this.player("Captain", SubclaimRole.CAPTAIN);
        this.member = this.player("Member", SubclaimRole.MEMBER);
    }

    private Player player(String name, SubclaimRole role) {
        Player player = mock(Player.class);
        when(player.getName()).thenReturn(name);
        when(player.hasPermission("lazarus.subclaim.bypass")).thenReturn(false);
        this.factions.roles.put(player, role);
        return player;
    }

    private MaterialData attachableData() {
        MaterialData data = mock(MaterialData.class, org.mockito.Mockito.withSettings()
            .extraInterfaces(Attachable.class));
        when(((Attachable) data).getAttachedFace()).thenReturn(BlockFace.DOWN);
        return data;
    }

    private Sign signState(String[] lines, MaterialData data) {
        Sign sign = mock(Sign.class);
        String[] safeLines = lines == null ? new String[] { "", "", "", "" } : lines;
        when(sign.getLines()).thenReturn(safeLines);
        when(sign.getLine(0)).thenReturn(safeLines.length > 0 ? safeLines[0] : "");
        when(sign.getLine(1)).thenReturn(safeLines.length > 1 ? safeLines[1] : "");
        when(sign.getData()).thenReturn(data);
        return sign;
    }

    private Block chestWithSign(String[] signLines) {
        Block chest = mock(Block.class);
        when(chest.getType()).thenReturn(Material.CHEST);
        Block air = mock(Block.class);
        when(air.getType()).thenReturn(Material.AIR);
        when(chest.getRelative(any(BlockFace.class))).thenReturn(air);
        when(chest.getLocation()).thenReturn(new Location(mock(World.class), 110, 4, 110));
        Block signBlock = mock(Block.class);
        when(signBlock.getType()).thenReturn(Material.SIGN_POST);
        MaterialData data = this.attachableData();
        Sign sign = this.signState(signLines, data);
        when(signBlock.getState()).thenReturn(sign);
        when(signBlock.getRelative(BlockFace.DOWN)).thenReturn(chest);
        when(chest.getRelative(BlockFace.UP)).thenReturn(signBlock);
        Chest chestState = mock(Chest.class);
        Inventory inventory = mock(Inventory.class);
        when(chestState.getInventory()).thenReturn(inventory);
        when(inventory.getHolder()).thenReturn(mock(org.bukkit.inventory.InventoryHolder.class));
        when(chestState.getBlock()).thenReturn(chest);
        when(chest.getState()).thenReturn(chestState);
        return chest;
    }

    private Block signBlockAttachedTo(Block chest, String[] stateLines) {
        Block signBlock = chest.getRelative(BlockFace.UP);
        Sign state = this.signState(stateLines, this.attachableData());
        when(signBlock.getState()).thenReturn(state);
        return signBlock;
    }

    private Block plainChest() {
        Block chest = mock(Block.class);
        when(chest.getType()).thenReturn(Material.CHEST);
        Block air = mock(Block.class);
        when(air.getType()).thenReturn(Material.AIR);
        when(chest.getRelative(any(BlockFace.class))).thenReturn(air);
        when(chest.getLocation()).thenReturn(new Location(mock(World.class), 110, 4, 110));
        Chest chestState = mock(Chest.class);
        Inventory inventory = mock(Inventory.class);
        when(chestState.getInventory()).thenReturn(inventory);
        when(inventory.getHolder()).thenReturn(mock(org.bukkit.inventory.InventoryHolder.class));
        when(chestState.getBlock()).thenReturn(chest);
        when(chest.getState()).thenReturn(chestState);
        return chest;
    }

    @Test
    void lifecycleRegistrationAndAnnotations() throws Exception {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        for(String name : new String[] { "onSignChange", "onPlayerInteract", "onBlockBreak",
            "onSignBreakEvent", "onInventoryMoveItem" }) {
            Method method = null;
            for(Method candidate : SubclaimService.class.getMethods()) {
                if(candidate.getName().equals(name)) method = candidate;
            }
            assertTrue(method != null);
            assertTrue(method.getAnnotation(org.bukkit.event.EventHandler.class).ignoreCancelled());
        }
    }

    @Test
    void signChangeIgnoresOtherBlocksAndLines() {
        Block plainBlock = mock(Block.class);
        org.bukkit.block.BlockState plainState = mock(org.bukkit.block.BlockState.class);
        when(plainState.getData()).thenReturn(mock(MaterialData.class));
        when(plainBlock.getState()).thenReturn(plainState);
        Block below = mock(Block.class);
        when(below.getType()).thenReturn(Material.STONE);
        when(plainBlock.getRelative(BlockFace.DOWN)).thenReturn(below);
        SignChangeEvent event = new SignChangeEvent(plainBlock, this.leader,
            new String[] { "other", "", "", "" });
        this.service.onSignChange(event);
        assertFalse(event.isCancelled());
        assertEquals(0, this.factions.sameFactionCalls);
    }

    @Test
    void signChangeGuardsNoFactionClaimExistingAndRoleDenials() {
        Block chest = this.chestWithSign(null);
        Block signBlock = this.signBlockAttachedTo(chest, new String[] { "" });
        SignChangeEvent noFaction = new SignChangeEvent(signBlock, this.member,
            new String[] { "[subclaim]", "leader", "", "" });
        this.factions.hasFaction = false;
        this.service.onSignChange(noFaction);
        assertFalse(noFaction.isCancelled());
        verify(this.member).sendMessage("PNOT_FACTION");

        this.factions.hasFaction = true;
        this.factions.sameFaction = false;
        SignChangeEvent wrongClaim = new SignChangeEvent(signBlock, this.member,
            new String[] { "[subclaim]", "leader", "", "" });
        this.service.onSignChange(wrongClaim);
        assertTrue(wrongClaim.isCancelled());
        verify(this.member).sendMessage("PNOT_OWN");

        this.factions.sameFaction = true;
        Block existingChest = this.chestWithSign(new String[] { "[Subclaim]", "Leader", "", "" });
        Block existingSign = this.signBlockAttachedTo(existingChest,
            new String[] { "[Subclaim]", "Leader", "", "" });
        SignChangeEvent existing = new SignChangeEvent(existingSign, this.leader,
            new String[] { "[s]", "leader", "", "" });
        this.service.onSignChange(existing);
        assertTrue(existing.isCancelled());
        verify(this.leader).sendMessage("PEXISTS");

        Block deniedChest = this.chestWithSign(null);
        Block deniedSign = this.signBlockAttachedTo(deniedChest, new String[] { "" });
        SignChangeEvent denied = new SignChangeEvent(deniedSign, this.captain,
            new String[] { "[subclaim]", "leader", "", "" });
        this.service.onSignChange(denied);
        assertTrue(denied.isCancelled());
        verify(this.captain).sendMessage("PMUST_LEADER");
    }

    @Test
    void signChangeCreatesLeaderCoLeaderCaptainAndDefaultSigns() {
        Block chest = this.chestWithSign(null);
        Block sign = this.signBlockAttachedTo(chest, new String[] { "" });
        SignChangeEvent leaderEvent = new SignChangeEvent(sign, this.leader,
            new String[] { "[subclaim]", "leader", "", "" });
        this.service.onSignChange(leaderEvent);
        assertFalse(leaderEvent.isCancelled());
        assertEquals("[Subclaim]", leaderEvent.getLines()[0]);
        assertEquals("Leader", leaderEvent.getLines()[1]);
        assertEquals(1, this.factions.factionMessages.size());
        assertTrue(this.factions.factionMessages.get(0).startsWith("Pcreated Leader"));

        Block coChest = this.chestWithSign(null);
        Block coSign = this.signBlockAttachedTo(coChest, new String[] { "" });
        SignChangeEvent coEvent = new SignChangeEvent(coSign, this.captain,
            new String[] { "[subclaim]", "coleader", "", "" });
        this.service.onSignChange(coEvent);
        assertTrue(coEvent.isCancelled());
        verify(this.captain).sendMessage("PMUST_CO_LEADER");

        Block captainChest = this.chestWithSign(null);
        Block captainSign = this.signBlockAttachedTo(captainChest, new String[] { "" });
        SignChangeEvent captainEvent = new SignChangeEvent(captainSign, this.leader,
            new String[] { "[subclaim]", "officer", "", "" });
        this.service.onSignChange(captainEvent);
        assertFalse(captainEvent.isCancelled());
        assertEquals("Captains", captainEvent.getLines()[1]);

        Block defaultChest = this.chestWithSign(null);
        Block defaultSign = this.signBlockAttachedTo(defaultChest, new String[] { "" });
        SignChangeEvent defaultEvent = new SignChangeEvent(defaultSign, this.captain,
            new String[] { "[subclaim]", "", "", "" });
        this.service.onSignChange(defaultEvent);
        assertFalse(defaultEvent.isCancelled());
        assertEquals("[Subclaim]", defaultEvent.getLines()[0]);
        assertEquals("Captain", defaultEvent.getLines()[1]);

        Block memberChest = this.chestWithSign(null);
        Block memberSign = this.signBlockAttachedTo(memberChest, new String[] { "" });
        SignChangeEvent memberEvent = new SignChangeEvent(memberSign, this.member,
            new String[] { "[subclaim]", "anything", "", "" });
        this.service.onSignChange(memberEvent);
        assertFalse(memberEvent.isCancelled());
        assertEquals("anything", memberEvent.getLines()[1]);
    }

    @Test
    void interactGuardsAndRoleChecks() {
        Block chest = this.chestWithSign(new String[] { "[Subclaim]", "Leader", "", "" });
        PlayerInteractEvent denied = new PlayerInteractEvent(this.member,
            Action.RIGHT_CLICK_BLOCK, null, chest, BlockFace.UP);
        this.service.onPlayerInteract(denied);
        assertTrue(denied.isCancelled());
        verify(this.member).sendMessage("PNO_OPEN");

        PlayerInteractEvent leaderAllowed = new PlayerInteractEvent(this.leader,
            Action.RIGHT_CLICK_BLOCK, null, chest, BlockFace.UP);
        this.service.onPlayerInteract(leaderAllowed);
        assertFalse(leaderAllowed.isCancelled());

        this.eotw.active = true;
        PlayerInteractEvent eotwAllowed = new PlayerInteractEvent(this.member,
            Action.RIGHT_CLICK_BLOCK, null, chest, BlockFace.UP);
        this.service.onPlayerInteract(eotwAllowed);
        assertFalse(eotwAllowed.isCancelled());
        this.eotw.active = false;

        this.factions.sameNonRaidable = false;
        PlayerInteractEvent raidable = new PlayerInteractEvent(this.member,
            Action.RIGHT_CLICK_BLOCK, null, chest, BlockFace.UP);
        this.service.onPlayerInteract(raidable);
        assertFalse(raidable.isCancelled());
        this.factions.sameNonRaidable = true;

        when(this.member.hasPermission("lazarus.subclaim.bypass")).thenReturn(true);
        PlayerInteractEvent bypass = new PlayerInteractEvent(this.member,
            Action.RIGHT_CLICK_BLOCK, null, chest, BlockFace.UP);
        this.service.onPlayerInteract(bypass);
        assertFalse(bypass.isCancelled());
        when(this.member.hasPermission("lazarus.subclaim.bypass")).thenReturn(false);

        PlayerInteractEvent leftClick = new PlayerInteractEvent(this.member,
            Action.LEFT_CLICK_BLOCK, null, chest, BlockFace.UP);
        this.service.onPlayerInteract(leftClick);
        assertFalse(leftClick.isCancelled());
    }

    @Test
    void interactCoLeaderCaptainAndDefaultNameRules() {
        Block coChest = this.chestWithSign(new String[] { "[Subclaim]", "CoLeaders", "", "" });
        PlayerInteractEvent coDenied = new PlayerInteractEvent(this.captain,
            Action.RIGHT_CLICK_BLOCK, null, coChest, BlockFace.UP);
        this.service.onPlayerInteract(coDenied);
        assertTrue(coDenied.isCancelled());

        Block captainChest = this.chestWithSign(new String[] { "[Subclaim]", "Captains", "", "" });
        PlayerInteractEvent captainAllowed = new PlayerInteractEvent(this.captain,
            Action.RIGHT_CLICK_BLOCK, null, captainChest, BlockFace.UP);
        this.service.onPlayerInteract(captainAllowed);
        assertFalse(captainAllowed.isCancelled());

        Block nameChest = this.chestWithSign(new String[] { "[Subclaim]", "Member", "", "" });
        PlayerInteractEvent namedMember = new PlayerInteractEvent(this.member,
            Action.RIGHT_CLICK_BLOCK, null, nameChest, BlockFace.UP);
        this.service.onPlayerInteract(namedMember);
        assertFalse(namedMember.isCancelled());

        PlayerInteractEvent notNamedCaptain = new PlayerInteractEvent(this.captain,
            Action.RIGHT_CLICK_BLOCK, null, nameChest, BlockFace.UP);
        this.service.onPlayerInteract(notNamedCaptain);
        assertFalse(notNamedCaptain.isCancelled());

        Player other = this.player("Other", SubclaimRole.MEMBER);
        PlayerInteractEvent otherDenied = new PlayerInteractEvent(other,
            Action.RIGHT_CLICK_BLOCK, null, nameChest, BlockFace.UP);
        this.service.onPlayerInteract(otherDenied);
        assertTrue(otherDenied.isCancelled());
        verify(other).sendMessage("PNO_OPEN");
    }

    @Test
    void blockBreakChestAndSignRules() {
        Block chest = this.chestWithSign(new String[] { "[Subclaim]", "CoLeaders", "", "" });
        BlockBreakEvent denied = new BlockBreakEvent(chest, this.captain);
        this.service.onBlockBreak(denied);
        assertTrue(denied.isCancelled());
        verify(this.captain).sendMessage("PNO_DESTROY_SUBCLAIM");

        BlockBreakEvent leaderAllowed = new BlockBreakEvent(chest, this.leader);
        this.service.onBlockBreak(leaderAllowed);
        assertFalse(leaderAllowed.isCancelled());

        Block captainChest = this.chestWithSign(new String[] { "[Subclaim]", "Captains", "", "" });
        BlockBreakEvent captainAllowed = new BlockBreakEvent(captainChest, this.captain);
        this.service.onBlockBreak(captainAllowed);
        assertFalse(captainAllowed.isCancelled());

        Block plainChest = this.chestWithSign(new String[] { "[Subclaim]", "Member", "", "" });
        BlockBreakEvent memberDefault = new BlockBreakEvent(plainChest, this.member);
        this.service.onBlockBreak(memberDefault);
        assertTrue(memberDefault.isCancelled());

        Block signChest = this.chestWithSign(new String[] { "[Subclaim]", "Leader", "", "" });
        Block signBlock = signChest.getRelative(BlockFace.UP);
        BlockBreakEvent signDenied = new BlockBreakEvent(signBlock, this.member);
        this.service.onSignBreakEvent(signDenied);
        assertTrue(signDenied.isCancelled());
        verify(this.member).sendMessage("PNO_DESTROY_SIGN");

        BlockBreakEvent signAllowed = new BlockBreakEvent(signBlock, this.leader);
        this.service.onSignBreakEvent(signAllowed);
        assertFalse(signAllowed.isCancelled());
    }

    @Test
    void signBreakIgnoresOtherBlocksTitlesAndEotw() {
        Block sign = mock(Block.class);
        when(sign.getType()).thenReturn(Material.SIGN_POST);
        Sign signState = mock(Sign.class);
        when(signState.getLine(0)).thenReturn("Other");
        when(sign.getState()).thenReturn(signState);
        BlockBreakEvent otherTitle = new BlockBreakEvent(sign, this.member);
        this.service.onSignBreakEvent(otherTitle);
        assertFalse(otherTitle.isCancelled());

        Block chest = this.chestWithSign(new String[] { "[Subclaim]", "Leader", "", "" });
        Block subclaimSign = chest.getRelative(BlockFace.UP);
        this.eotw.active = true;
        BlockBreakEvent eotwEvent = new BlockBreakEvent(subclaimSign, this.member);
        this.service.onSignBreakEvent(eotwEvent);
        assertFalse(eotwEvent.isCancelled());
        this.eotw.active = false;

        BlockBreakEvent noFaction = new BlockBreakEvent(subclaimSign, this.member);
        this.factions.hasFaction = false;
        this.service.onSignBreakEvent(noFaction);
        assertFalse(noFaction.isCancelled());
        this.factions.hasFaction = true;

        BlockBreakEvent raid = new BlockBreakEvent(subclaimSign, this.member);
        this.factions.sameNonRaidable = false;
        this.service.onSignBreakEvent(raid);
        assertFalse(raid.isCancelled());
        this.factions.sameNonRaidable = true;

        when(this.member.hasPermission("lazarus.subclaim.bypass")).thenReturn(true);
        BlockBreakEvent bypass = new BlockBreakEvent(subclaimSign, this.member);
        this.service.onSignBreakEvent(bypass);
        assertFalse(bypass.isCancelled());
        when(this.member.hasPermission("lazarus.subclaim.bypass")).thenReturn(false);

        BlockBreakEvent captainDenied = new BlockBreakEvent(subclaimSign, this.captain);
        this.service.onSignBreakEvent(captainDenied);
        assertTrue(captainDenied.isCancelled());
    }

    @Test
    void inventoryMoveChecksChestDoubleChestAndHopperDestination() {
        Block chest = mock(Block.class);
        when(chest.getType()).thenReturn(Material.CHEST);
        Block air = mock(Block.class);
        when(air.getType()).thenReturn(Material.AIR);
        when(chest.getRelative(any(BlockFace.class))).thenReturn(air);
        Block signBlock = mock(Block.class);
        when(signBlock.getType()).thenReturn(Material.SIGN_POST);
        MaterialData data = this.attachableData();
        Sign sign = this.signState(new String[] { "[Subclaim]", "Leader", "", "" }, data);
        when(signBlock.getState()).thenReturn(sign);
        when(signBlock.getRelative(BlockFace.DOWN)).thenReturn(chest);
        when(chest.getRelative(BlockFace.UP)).thenReturn(signBlock);
        Chest chestState = mock(Chest.class);
        Inventory source = mock(Inventory.class);
        when(chestState.getInventory()).thenReturn(source);
        when(source.getHolder()).thenReturn(chestState);
        when(chestState.getBlock()).thenReturn(chest);
        Location location = mock(Location.class);
        when(location.getBlock()).thenReturn(chest);
        when(chestState.getLocation()).thenReturn(location);
        when(chest.getState()).thenReturn(chestState);
        Inventory destination = mock(Inventory.class);
        when(destination.getType()).thenReturn(InventoryType.HOPPER);
        InventoryMoveItemEvent event = new InventoryMoveItemEvent(source, mock(org.bukkit.inventory.ItemStack.class),
            destination, true);
        this.service.onInventoryMoveItem(event);
        assertTrue(event.isCancelled());

        when(destination.getType()).thenReturn(InventoryType.CHEST);
        InventoryMoveItemEvent nonHopper = new InventoryMoveItemEvent(source,
            mock(org.bukkit.inventory.ItemStack.class), destination, true);
        this.service.onInventoryMoveItem(nonHopper);
        assertFalse(nonHopper.isCancelled());

        DoubleChest doubleChest = mock(DoubleChest.class);
        when(source.getHolder()).thenReturn(doubleChest);
        when(doubleChest.getLocation()).thenReturn(location);
        when(doubleChest.getLeftSide()).thenReturn(chestState);
        when(doubleChest.getRightSide()).thenReturn(chestState);
        when(destination.getType()).thenReturn(InventoryType.HOPPER);
        InventoryMoveItemEvent doubleEvent = new InventoryMoveItemEvent(source,
            mock(org.bukkit.inventory.ItemStack.class), destination, true);
        this.service.onInventoryMoveItem(doubleEvent);
        assertTrue(doubleEvent.isCancelled());
    }
}
