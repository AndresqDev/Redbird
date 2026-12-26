package me.qiooip.lazarus.modules.factions.selection;

import me.qiooip.lazarus.core.Module;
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
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class SelectionModule implements Module, SelectionApi {

    private final SelectionService service;

    public SelectionModule(
        SelectionSettings settings,
        SelectionItems items,
        SelectionGlass glass,
        SelectionScheduler scheduler,
        SelectionServer server,
        SelectionMessages messages,
        SelectionLog log,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new SelectionService(settings, items, glass, scheduler, server, messages, log, listenerRegistrar);
    }

    @Override
    public String name() {
        return "selection";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void disable() {
        this.service.disable();
    }

    @Override
    public Selection getSelection(Player player) {
        return this.service.getSelection(player);
    }

    @Override
    public void removeSelectionProcess(Player player) {
        this.service.removeSelectionProcess(player);
    }

    @Override
    public void toggleSelectionProcess(Player player, SelectionType selectionType, SelectionCheck check) {
        this.service.toggleSelectionProcess(player, selectionType, check);
    }

    @Override
    public void onPlayerInteract(PlayerInteractEvent event) {
        this.service.onPlayerInteract(event);
    }

    @Override
    public void onBlockBreak(BlockBreakEvent event) {
        this.service.onBlockBreak(event);
    }

    @Override
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        this.service.onEntityDamageByEntity(event);
    }

    @Override
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        this.service.onPlayerDropItem(event);
    }

    @Override
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        this.service.onPlayerChangedWorld(event);
    }

    @Override
    public void onPlayerLeaveFaction(PlayerLeaveFactionEvent event) {
        this.service.onPlayerLeaveFaction(event);
    }

    @Override
    public void onPlayerDeath(PlayerDeathEvent event) {
        this.service.onPlayerDeath(event);
    }

    @Override
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.service.onPlayerQuit(event);
    }
}
