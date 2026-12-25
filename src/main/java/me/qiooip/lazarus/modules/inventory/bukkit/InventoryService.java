package me.qiooip.lazarus.modules.inventory.bukkit;

import me.qiooip.lazarus.modules.inventory.api.InventoryApi;
import me.qiooip.lazarus.modules.inventory.api.InventoryItems;
import me.qiooip.lazarus.modules.inventory.api.InventoryMessage;
import me.qiooip.lazarus.modules.inventory.api.InventoryMessages;
import me.qiooip.lazarus.modules.inventory.api.InventoryStatistics;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class InventoryService implements InventoryApi, Listener {

    private final ProfilesApi profiles;
    private final InventoryMessages messages;
    private final InventoryItems items;
    private final InventoryStatistics statistics;
    private final ListenerRegistrar listenerRegistrar;
    private final Set<UUID> invsee = new HashSet<>();
    private boolean listenerRegistered;

    public InventoryService(
        ProfilesApi profiles,
        InventoryMessages messages,
        InventoryItems items,
        InventoryStatistics statistics,
        ListenerRegistrar listenerRegistrar
    ) {
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.items = Objects.requireNonNull(items, "items");
        this.statistics = Objects.requireNonNull(statistics, "statistics");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.invsee.clear();

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @Override
    public void openInvseeInventory(Player player, Player target) {
        this.invsee.add(player.getUniqueId());
        player.openInventory(target.getInventory());
    }

    @Override
    public void fillWaterBottles(Player player) {
        ItemStack item = player.getItemInHand();

        if(item == null || item.getType() != Material.GLASS_BOTTLE) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                InventoryMessage.FILL_BOTTLE_NO_GLASS_BOTTLE));
            return;
        }

        Block block = player.getTargetBlock((HashSet<Byte>) null, 5);

        if(block == null || (block.getType() != Material.CHEST && block.getType() != Material.TRAPPED_CHEST)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                InventoryMessage.FILL_BOTTLE_CHEST_NOT_FOUND));
            return;
        }

        Chest chest = (Chest) block.getState();

        if(chest.getInventory().firstEmpty() == -1) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                InventoryMessage.FILL_BOTTLE_ALREADY_FULL));
            return;
        }

        int total = 0;

        for(int i = 0; i < item.getAmount(); i++) {
            if(chest.getInventory().firstEmpty() == -1) break;

            chest.getInventory().addItem(this.items.createWaterBottle());
            total++;
        }

        if(item.getAmount() == total) {
            player.setItemInHand(new ItemStack(Material.AIR));
        } else {
            item.setAmount(item.getAmount() - total);
        }

        player.sendMessage(this.messages.prefix() + this.messages.message(
            InventoryMessage.FILL_BOTTLE_FILLED).replace("<amount>", String.valueOf(total)));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if(event.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        if(event.getBlock().getType() != Material.STONE && event.getBlock().getType() != Material.COBBLESTONE) return;
        if(this.profiles.getUserdata(event.getPlayer()).getSettings().isCobble()) return;

        this.statistics.increaseMineBlock(event.getPlayer(), event.getBlock().getType());
        event.getBlock().setType(Material.AIR);

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        if(event.getItem().getItemStack().getType() != Material.COBBLESTONE) return;
        if(this.profiles.getUserdata(event.getPlayer()).getSettings().isCobble()) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if(!this.invsee.contains(event.getWhoClicked().getUniqueId())) return;
        if(event.getWhoClicked().hasPermission("lazarus.invsee.edit")) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClose(InventoryCloseEvent event) {
        this.invsee.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.invsee.remove(event.getPlayer().getUniqueId());
    }
}
