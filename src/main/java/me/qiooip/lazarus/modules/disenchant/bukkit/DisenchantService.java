package me.qiooip.lazarus.modules.disenchant.bukkit;

import me.qiooip.lazarus.modules.disenchant.api.DisenchantItems;
import me.qiooip.lazarus.modules.disenchant.api.DisenchantMessage;
import me.qiooip.lazarus.modules.disenchant.api.DisenchantMessages;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.Objects;

public final class DisenchantService implements Listener {

    private final DisenchantItems items;
    private final DisenchantMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public DisenchantService(
        DisenchantItems items,
        DisenchantMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.items = Objects.requireNonNull(items, "items");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() != Action.LEFT_CLICK_BLOCK
            || event.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        if(!event.hasItem() || event.getItem().getType() != Material.ENCHANTED_BOOK) return;
        if(event.getClickedBlock().getType() != Material.ENCHANTMENT_TABLE) return;

        event.setCancelled(true);
        event.getPlayer().setItemInHand(this.items.createBook());
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(
            DisenchantMessage.BOOK_DISENCHANT));
    }
}
