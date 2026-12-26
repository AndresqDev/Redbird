package me.qiooip.lazarus.selection;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacySelectionWiring;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.modules.factions.api.SelectionApi;
import me.qiooip.lazarus.utils.ManagerEnabler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Objects;

public class SelectionManager implements Listener, ManagerEnabler {

    private final SelectionApi api;

    public SelectionManager() {
        this(LegacySelectionWiring.createModule(Lazarus.getInstance()));
        ((Module) this.api).start();
    }

    public SelectionManager(SelectionApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    public static SelectionManager attach(SelectionApi api) {
        return new SelectionManager(api);
    }

    public void disable() {
        this.api.disable();
    }

    public Selection getSelection(Player player) {
        return this.api.getSelection(player);
    }

    public void removeSelectionProcess(Player player) {
        this.api.removeSelectionProcess(player);
    }

    public void toggleSelectionProcess(Player player, SelectionType selectionType, SelectionCheck check) {
        this.api.toggleSelectionProcess(player, selectionType, check);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        this.api.onPlayerInteract(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        this.api.onBlockBreak(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        this.api.onEntityDamageByEntity(event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        this.api.onPlayerDropItem(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        this.api.onPlayerChangedWorld(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerLeaveFaction(PlayerLeaveFactionEvent event) {
        this.api.onPlayerLeaveFaction(event);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        this.api.onPlayerDeath(event);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.api.onPlayerQuit(event);
    }
}
