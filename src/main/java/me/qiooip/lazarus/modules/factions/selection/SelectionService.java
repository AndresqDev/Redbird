package me.qiooip.lazarus.modules.factions.selection;

import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.modules.factions.api.SelectionApi;
import me.qiooip.lazarus.modules.factions.api.SelectionGlass;
import me.qiooip.lazarus.modules.factions.api.SelectionItems;
import me.qiooip.lazarus.modules.factions.api.SelectionLog;
import me.qiooip.lazarus.modules.factions.api.SelectionMessages;
import me.qiooip.lazarus.modules.factions.api.SelectionScheduler;
import me.qiooip.lazarus.modules.factions.api.SelectionServer;
import me.qiooip.lazarus.modules.factions.api.SelectionSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionCheck;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class SelectionService implements SelectionApi, Listener {

    private final SelectionSettings settings;
    private final SelectionItems items;
    private final SelectionGlass glass;
    private final SelectionScheduler scheduler;
    private final SelectionServer server;
    private final SelectionMessages messages;
    private final SelectionLog log;
    private final ListenerRegistrar listenerRegistrar;

    private final Map<UUID, Selection> selections;
    private final EnumMap<SelectionType, ItemStack> selectionWands;

    private boolean started;
    private boolean stopped;
    private boolean listenerRegistered;

    public SelectionService(
        SelectionSettings settings,
        SelectionItems items,
        SelectionGlass glass,
        SelectionScheduler scheduler,
        SelectionServer server,
        SelectionMessages messages,
        SelectionLog log,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.items = Objects.requireNonNull(items, "items");
        this.glass = Objects.requireNonNull(glass, "glass");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.server = Objects.requireNonNull(server, "server");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.log = Objects.requireNonNull(log, "log");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.selections = new HashMap<>();
        this.selectionWands = new EnumMap<>(SelectionType.class);
    }

    public void start() {
        if(this.started) return;

        this.loadSelectionWand("CLAIM");
        this.loadSelectionWand("SELECTION");
        this.selectionWands.put(SelectionType.SYSTEM_CLAIM, this.selectionWands.get(SelectionType.SELECTION));
        this.selectionWands.put(SelectionType.EVENT_CLAIM, this.selectionWands.get(SelectionType.SELECTION));

        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
        this.started = true;
        this.stopped = false;
    }

    public void stop() {
        if(this.stopped) return;
        this.stopped = true;
        this.disable();
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
        this.started = false;
    }

    @Override
    public void disable() {
        this.selections.forEach((uuid, selection) -> {
            Player player = this.server.getPlayer(uuid);
            if(player == null) return;

            player.getInventory().removeItem(selection.getWand());
        });

        this.selections.clear();
    }

    private void loadSelectionWand(String type) {
        ItemStack wandItem = this.items.parseItem(this.settings.wandMaterial(type));

        if(wandItem == null) {
            wandItem = this.items.defaultWand();
            this.log.log("&cCould not parse wand item. Using default (Gold Hoe)");
        }

        ItemStack wand = this.items.applyWand(wandItem, this.settings.wandName(type), this.settings.wandLore(type));
        this.selectionWands.put(SelectionType.valueOf(type), wand);
    }

    @Override
    public Selection getSelection(Player player) {
        return this.selections.get(player.getUniqueId());
    }

    private void startSelectionProcess(Player player, SelectionType selectionType, SelectionCheck check) {
        ItemStack wand = this.selectionWands.get(selectionType);
        player.getInventory().addItem(wand);

        this.selections.put(player.getUniqueId(), new Selection(player, selectionType, check, wand));
    }

    @Override
    public void removeSelectionProcess(Player player) {
        Selection selection = this.selections.remove(player.getUniqueId());
        if(selection == null) return;

        this.removeClaimingWand(player, selection);
    }

    private void removeClaimingWand(Player player, Selection selection) {
        player.getInventory().remove(selection.getWand());

        if(selection.getType() == SelectionType.CLAIM) {
            this.scheduler.async(() -> this.glass.clearSelectionVisuals(player));
        }
    }

    @Override
    public void toggleSelectionProcess(Player player, SelectionType selectionType, SelectionCheck check) {
        this.removeSelectionProcess(player);
        this.startSelectionProcess(player, selectionType, check);
    }

    @Override
    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() != Action.LEFT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if(player.getItemInHand() == null) return;

        Selection selection = this.getSelection(player);
        if(selection == null || selection.getType() == SelectionType.CLAIM) return;
        if(!player.getItemInHand().equals(selection.getWand())) return;

        event.setCancelled(true);
        Selection copy = selection.clone();

        boolean leftClick = false;

        if(event.getAction() == Action.LEFT_CLICK_BLOCK) {
            selection.setPosOne(event.getClickedBlock().getLocation());
            leftClick = true;
        } else if(event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            selection.setPosTwo(event.getClickedBlock().getLocation());
        }

        if(selection.getCheck() != null && !selection.getCheck().check(selection, player, event.getClickedBlock())) {
            this.selections.put(player.getUniqueId(), copy);
            return;
        }

        player.sendMessage(this.messages.prefix() + (leftClick ? this.messages.locationOneSet() : this.messages.locationTwoSet()));
    }

    @Override
    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Selection selection = this.getSelection(event.getPlayer());
        if(selection == null || !event.getPlayer().getItemInHand().equals(selection.getWand())) return;

        event.setCancelled(true);
    }

    @Override
    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getDamager() instanceof Player)) return;

        Player player = (Player) event.getDamager();

        Selection selection = this.getSelection(player);
        if(selection == null || !player.getItemInHand().equals(selection.getWand())) return;

        event.setCancelled(true);

        this.removeClaimingWand(player, selection);
        this.selections.remove(player.getUniqueId());
    }

    @Override
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Selection selection = this.getSelection(event.getPlayer());
        if(selection == null || !event.getItemDrop().getItemStack().equals(selection.getWand())) return;

        event.setCancelled(true);

        this.selections.remove(event.getPlayer().getUniqueId());
        this.scheduler.sync(() -> this.removeClaimingWand(event.getPlayer(), selection));
    }

    @Override
    @EventHandler(ignoreCancelled = true)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        this.removeSelectionProcess(event.getPlayer());
    }

    @Override
    @EventHandler(ignoreCancelled = true)
    public void onPlayerLeaveFaction(PlayerLeaveFactionEvent event) {
        Player player = event.getFactionPlayer().getPlayer();
        if(player == null) return;

        Selection selection = this.getSelection(player);
        if(selection == null || selection.getType() != SelectionType.CLAIM) return;

        this.removeSelectionProcess(player);
    }

    @Override
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Selection selection = this.selections.remove(event.getEntity().getUniqueId());
        if(selection == null) return;

        event.getDrops().remove(selection.getWand());
    }

    @Override
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.removeSelectionProcess(event.getPlayer());
    }
}
