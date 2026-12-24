package me.qiooip.lazarus.modules.kits.bukkit;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public final class KitsListener implements Listener {

    private final KitsService service;

    public KitsListener(KitsService service) {
        this.service = service;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        this.service.handleInventoryClick(event);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.service.handlePlayerJoin(event);
    }

    @EventHandler
    public void onSignChange(SignChangeEvent event) {
        this.service.handleSignChange(event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onPlayerInteract(PlayerInteractEvent event) {
        this.service.handlePlayerInteract(event);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        this.service.handleBlockBreak(event);
    }
}
