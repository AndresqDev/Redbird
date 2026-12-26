package me.qiooip.lazarus.modules.factions.selection;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.modules.factions.api.SelectionGlass;
import me.qiooip.lazarus.modules.factions.api.SelectionItems;
import me.qiooip.lazarus.modules.factions.api.SelectionLog;
import me.qiooip.lazarus.modules.factions.api.SelectionMessages;
import me.qiooip.lazarus.modules.factions.api.SelectionScheduler;
import me.qiooip.lazarus.modules.factions.api.SelectionServer;
import me.qiooip.lazarus.modules.factions.api.SelectionSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.invocation.Invocation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SelectionServiceTest {

    private FakeSettings settings;
    private FakeItems items;
    private FakeGlass glass;
    private FakeScheduler scheduler;
    private FakeServer server;
    private FakeMessages messages;
    private FakeLog log;
    private RecordingListenerRegistrar listeners;
    private SelectionService service;
    private Player player;
    private PlayerInventory inventory;
    private ItemStack claimWand;
    private ItemStack selectionWand;
    private ItemStack defaultWand;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSettings();
        this.items = new FakeItems();
        this.glass = new FakeGlass();
        this.scheduler = new FakeScheduler();
        this.server = new FakeServer();
        this.messages = new FakeMessages();
        this.log = new FakeLog();
        this.listeners = new RecordingListenerRegistrar();
        this.service = new SelectionService(this.settings, this.items, this.glass, this.scheduler,
            this.server, this.messages, this.log, this.listeners);
        this.player = mock(Player.class);
        this.inventory = mock(PlayerInventory.class);
        this.claimWand = mock(ItemStack.class);
        this.selectionWand = mock(ItemStack.class);
        this.defaultWand = mock(ItemStack.class);
        when(this.player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(this.player.getInventory()).thenReturn(this.inventory);
        this.items.parse.put("CLAIM:0", this.claimWand);
        this.items.parse.put("SELECTION:0", this.selectionWand);
        this.items.defaultWand = this.defaultWand;
        this.settings.materials.put("CLAIM", "CLAIM:0");
        this.settings.materials.put("SELECTION", "SELECTION:0");
    }

    @Test
    void startLoadsWandsWithFallbackAndSharesSelectionWandWithSystemAndEventTypes() {
        this.settings.materials.put("CLAIM", "CLAIM:0");
        this.settings.materials.put("SELECTION", "bad");
        this.items.parse.put("bad", null);
        this.service.start();

        assertEquals(Arrays.asList("CLAIM", "SELECTION"), this.settings.materialCalls);
        assertEquals(Arrays.asList("Claim Name", "Selection Name"), this.items.names);
        assertEquals(Arrays.asList(Arrays.asList("Claim Lore"), Arrays.asList("Selection Lore")), this.items.lores);
        assertEquals(Arrays.asList("&cCould not parse wand item. Using default (Gold Hoe)"), this.log.messages);
        assertEquals(1, this.listeners.registered.size());

        this.service.toggleSelectionProcess(this.player, SelectionType.CLAIM, null);
        assertEquals(this.claimWand, this.service.getSelection(this.player).getWand());
        this.service.toggleSelectionProcess(this.player, SelectionType.SELECTION, null);
        assertEquals(this.defaultWand, this.service.getSelection(this.player).getWand());
        this.service.toggleSelectionProcess(this.player, SelectionType.SYSTEM_CLAIM, null);
        assertSame(this.service.getSelection(this.player).getWand(), this.defaultWand);
        this.service.toggleSelectionProcess(this.player, SelectionType.EVENT_CLAIM, null);
        assertSame(this.service.getSelection(this.player).getWand(), this.defaultWand);
    }

    @Test
    void removeSelectionProcessRemovesWandAndClearsGlassOnlyForClaimType() {
        this.service.start();
        this.service.toggleSelectionProcess(this.player, SelectionType.CLAIM, null);

        this.service.removeSelectionProcess(this.player);

        assertNull(this.service.getSelection(this.player));
        verify(this.inventory).remove(this.claimWand);
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();
        assertEquals(Arrays.asList(this.player), this.glass.cleared);

        this.service.removeSelectionProcess(this.player);
        assertEquals(0, this.scheduler.asyncTasks.size());

        this.service.toggleSelectionProcess(this.player, SelectionType.SELECTION, null);
        this.service.removeSelectionProcess(this.player);
        assertNull(this.service.getSelection(this.player));
        assertEquals(0, this.scheduler.asyncTasks.size());
    }

    @Test
    void toggleRemovesPreviousSelectionAndAddsNewWand() {
        this.service.start();
        this.service.toggleSelectionProcess(this.player, SelectionType.CLAIM, null);
        Selection first = this.service.getSelection(this.player);

        this.service.toggleSelectionProcess(this.player, SelectionType.SELECTION, null);

        Selection second = this.service.getSelection(this.player);
        assertNotSame(first, second);
        assertEquals(SelectionType.SELECTION, second.getType());
        verify(this.inventory).remove(this.claimWand);
        verify(this.inventory, org.mockito.Mockito.times(2)).addItem(any(ItemStack.class));
        this.scheduler.runAsync();
        assertEquals(Arrays.asList(this.player), this.glass.cleared);
    }

    @Test
    void interactUpdatesPositionsRestoresCopyOnFailedCheckAndSendsMessages() {
        this.service.start();
        AtomicReference<Selection> checked = new AtomicReference<>();
        boolean[] allowed = { false };
        this.service.toggleSelectionProcess(this.player, SelectionType.SYSTEM_CLAIM,
            (selection, checkedPlayer, block) -> {
                checked.set(selection);
                return allowed[0];
            });
        Selection initial = this.service.getSelection(this.player);
        World world = mock(World.class);
        Location location = new Location(world, 1.5D, 64D, 2.5D);
        Block block = mock(Block.class);
        when(block.getLocation()).thenReturn(location);
        when(this.player.getItemInHand()).thenReturn(this.selectionWand);
        PlayerInteractEvent event = new PlayerInteractEvent(this.player,
            Action.LEFT_CLICK_BLOCK, this.selectionWand, block, BlockFace.UP);

        this.service.onPlayerInteract(event);

        assertEquals(Event.Result.DENY, event.useInteractedBlock());
        assertSame(initial, checked.get());
        assertEquals(location, initial.getPosOne());
        Selection restored = this.service.getSelection(this.player);
        assertNotSame(initial, restored);
        assertNull(restored.getPosOne());
        assertTrue(this.messagesSent().isEmpty());

        allowed[0] = true;
        this.service.toggleSelectionProcess(this.player, SelectionType.SYSTEM_CLAIM,
            (selection, checkedPlayer, clickedBlock) -> true);
        PlayerInteractEvent allowedEvent = new PlayerInteractEvent(this.player,
            Action.LEFT_CLICK_BLOCK, this.selectionWand, block, BlockFace.UP);
        this.service.onPlayerInteract(allowedEvent);

        Selection active = this.service.getSelection(this.player);
        assertEquals(location, active.getPosOne());
        assertEquals(Arrays.asList("PREFIX+one"), this.messagesSent());

        clearInvocations(this.player);
        PlayerInteractEvent rightEvent = new PlayerInteractEvent(this.player,
            Action.RIGHT_CLICK_BLOCK, this.selectionWand, block, BlockFace.UP);
        this.service.onPlayerInteract(rightEvent);

        assertEquals(location, active.getPosTwo());
        assertEquals(Arrays.asList("PREFIX+two"), this.messagesSent());
    }

    @Test
    void claimSelectionIsIgnoredBySelectionInteractAndBlockBreakCancelsWand() {
        this.service.start();
        this.service.toggleSelectionProcess(this.player, SelectionType.CLAIM, null);
        when(this.player.getItemInHand()).thenReturn(this.claimWand);
        BlockBlockHolder holder = new BlockBlockHolder();
        PlayerInteractEvent interact = new PlayerInteractEvent(this.player,
            Action.LEFT_CLICK_BLOCK, this.claimWand, holder.block, BlockFace.UP);

        this.service.onPlayerInteract(interact);
        assertFalse(interact.useInteractedBlock() == Event.Result.DENY);

        BlockBreakEvent breakEvent = new BlockBreakEvent(holder.block, this.player);
        this.service.onBlockBreak(breakEvent);
        assertTrue(breakEvent.isCancelled());

        when(this.player.getItemInHand()).thenReturn(mock(ItemStack.class));
        BlockBreakEvent allowed = new BlockBreakEvent(holder.block, this.player);
        this.service.onBlockBreak(allowed);
        assertFalse(allowed.isCancelled());
    }

    @Test
    void damageAndDropCancelAndRemoveWandWithConfiguredScheduling() {
        this.service.start();
        this.service.toggleSelectionProcess(this.player, SelectionType.CLAIM, null);
        when(this.player.getItemInHand()).thenReturn(this.claimWand);
        EntityDamageByEntityEvent damage = new EntityDamageByEntityEvent(this.player,
            mock(Entity.class), DamageCause.ENTITY_ATTACK, 1.0D);

        this.service.onEntityDamageByEntity(damage);

        assertTrue(damage.isCancelled());
        assertNull(this.service.getSelection(this.player));
        verify(this.inventory).remove(this.claimWand);
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();
        assertEquals(1, this.glass.cleared.size());

        this.service.toggleSelectionProcess(this.player, SelectionType.CLAIM, null);
        Item item = mock(Item.class);
        when(item.getItemStack()).thenReturn(this.claimWand);
        PlayerDropItemEvent drop = new PlayerDropItemEvent(this.player, item);

        this.service.onPlayerDropItem(drop);

        assertTrue(drop.isCancelled());
        assertNull(this.service.getSelection(this.player));
        assertEquals(1, this.scheduler.syncTasks.size());
        this.scheduler.runSync();
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();
        assertEquals(2, this.glass.cleared.size());
    }

    @Test
    void deathQuitWorldChangeAndLeaveFactionRemoveSelectionsAsLegacy() {
        this.service.start();
        Selection claimSelection = this.toggle(SelectionType.CLAIM);
        List<ItemStack> drops = new ArrayList<>(Arrays.asList(this.claimWand, mock(ItemStack.class)));
        PlayerDeathEvent death = new PlayerDeathEvent(this.player, drops, 0, "death");

        this.service.onPlayerDeath(death);

        assertNull(this.service.getSelection(this.player));
        assertFalse(death.getDrops().contains(this.claimWand));

        this.toggle(SelectionType.SELECTION);
        PlayerChangedWorldEvent change = new PlayerChangedWorldEvent(this.player, mock(World.class));
        this.service.onPlayerChangedWorld(change);
        assertNull(this.service.getSelection(this.player));

        this.toggle(SelectionType.SELECTION);
        FactionPlayer factionPlayer = mock(FactionPlayer.class);
        when(factionPlayer.getPlayer()).thenReturn(this.player);
        PlayerLeaveFactionEvent leave = mock(PlayerLeaveFactionEvent.class);
        when(leave.getFactionPlayer()).thenReturn(factionPlayer);
        this.service.onPlayerLeaveFaction(leave);
        assertNotNull(this.service.getSelection(this.player));

        PlayerQuitEvent quit = new PlayerQuitEvent(this.player, "quit");
        this.service.onPlayerQuit(quit);
        assertNull(this.service.getSelection(this.player));

        this.toggle(SelectionType.CLAIM);
        this.service.onPlayerLeaveFaction(leave);
        assertNull(this.service.getSelection(this.player));
    }

    @Test
    void disableRemovesWandsForOnlinePlayersAndClearsSelections() {
        this.service.start();
        this.toggle(SelectionType.CLAIM);
        Player offline = mock(Player.class);
        UUID offlineId = UUID.randomUUID();
        when(offline.getUniqueId()).thenReturn(offlineId);
        PlayerInventory offlineInventory = mock(PlayerInventory.class);
        when(offline.getInventory()).thenReturn(offlineInventory);
        this.server.players.put(this.player.getUniqueId(), this.player);
        this.server.players.put(offlineId, offline);
        this.service.toggleSelectionProcess(offline, SelectionType.SELECTION, null);

        this.service.disable();

        verify(this.inventory).removeItem(this.claimWand);
        verify(offlineInventory).removeItem(this.selectionWand);
        assertNull(this.service.getSelection(this.player));
        assertNull(this.service.getSelection(offline));
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    private Selection toggle(SelectionType type) {
        this.service.toggleSelectionProcess(this.player, type, null);
        return this.service.getSelection(this.player);
    }

    private List<String> messagesSent() {
        List<String> result = new ArrayList<>();
        for(Invocation invocation : mockingDetails(this.player).getInvocations()) {
            if(invocation.getMethod().getName().equals("sendMessage")
                && invocation.getArguments().length == 1
                && invocation.getArguments()[0] instanceof String) {
                result.add((String) invocation.getArguments()[0]);
            }
        }
        return result;
    }

    private static final class BlockBlockHolder {

        private final Block block = mock(Block.class);
    }

    private static final class FakeSettings implements SelectionSettings {

        private final Map<String, String> materials = new HashMap<>();
        private final List<String> materialCalls = new ArrayList<>();

        @Override
        public String wandMaterial(String type) {
            this.materialCalls.add(type);
            return this.materials.get(type);
        }

        @Override
        public String wandName(String type) {
            return "CLAIM".equals(type) ? "Claim Name" : "Selection Name";
        }

        @Override
        public List<String> wandLore(String type) {
            return "CLAIM".equals(type) ? Arrays.asList("Claim Lore") : Arrays.asList("Selection Lore");
        }
    }

    private static final class FakeItems implements SelectionItems {

        private final Map<String, ItemStack> parse = new HashMap<>();
        private final List<String> names = new ArrayList<>();
        private final List<List<String>> lores = new ArrayList<>();
        private ItemStack defaultWand;

        @Override
        public ItemStack parseItem(String value) {
            return this.parse.get(value);
        }

        @Override
        public ItemStack defaultWand() {
            return this.defaultWand;
        }

        @Override
        public ItemStack applyWand(ItemStack base, String name, List<String> lore) {
            this.names.add(name);
            this.lores.add(lore);
            return base;
        }
    }

    private static final class FakeGlass implements SelectionGlass {

        private final List<Player> cleared = new ArrayList<>();

        @Override
        public void clearSelectionVisuals(Player player) {
            this.cleared.add(player);
        }
    }

    private static final class FakeScheduler implements SelectionScheduler {

        private final List<Runnable> syncTasks = new ArrayList<>();
        private final List<Runnable> asyncTasks = new ArrayList<>();

        @Override
        public void sync(Runnable runnable) {
            this.syncTasks.add(runnable);
        }

        @Override
        public void async(Runnable runnable) {
            this.asyncTasks.add(runnable);
        }

        private void runSync() {
            while(!this.syncTasks.isEmpty()) {
                this.syncTasks.remove(0).run();
            }
        }

        private void runAsync() {
            while(!this.asyncTasks.isEmpty()) {
                this.asyncTasks.remove(0).run();
            }
        }
    }

    private static final class FakeServer implements SelectionServer {

        private final Map<UUID, Player> players = new HashMap<>();

        @Override
        public Player getPlayer(UUID uuid) {
            return this.players.get(uuid);
        }
    }

    private static final class FakeMessages implements SelectionMessages {

        @Override
        public String prefix() {
            return "PREFIX+";
        }

        @Override
        public String locationOneSet() {
            return "one";
        }

        @Override
        public String locationTwoSet() {
            return "two";
        }
    }

    private static final class FakeLog implements SelectionLog {

        private final List<String> messages = new ArrayList<>();

        @Override
        public void log(String message) {
            this.messages.add(message);
        }
    }

    private static final class RecordingListenerRegistrar implements ListenerRegistrar {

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
}
