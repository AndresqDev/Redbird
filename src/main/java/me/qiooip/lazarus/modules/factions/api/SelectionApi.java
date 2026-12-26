package me.qiooip.lazarus.modules.factions.api;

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
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;

public interface SelectionApi {

    void disable();

    Selection getSelection(Player player);

    void removeSelectionProcess(Player player);

    void toggleSelectionProcess(Player player, SelectionType selectionType, SelectionCheck check);

    void onPlayerInteract(PlayerInteractEvent event);

    void onBlockBreak(BlockBreakEvent event);

    void onEntityDamageByEntity(EntityDamageByEntityEvent event);

    void onPlayerDropItem(PlayerDropItemEvent event);

    void onPlayerChangedWorld(PlayerChangedWorldEvent event);

    void onPlayerLeaveFaction(PlayerLeaveFactionEvent event);

    void onPlayerDeath(PlayerDeathEvent event);

    void onPlayerQuit(PlayerQuitEvent event);
}
