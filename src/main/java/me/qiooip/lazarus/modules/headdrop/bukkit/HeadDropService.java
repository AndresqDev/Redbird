package me.qiooip.lazarus.modules.headdrop.bukkit;

import me.qiooip.lazarus.modules.headdrop.api.HeadDropDrops;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropItems;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropMessage;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropMessages;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

public final class HeadDropService implements Listener {

    private static final String PERMISSION = "lazarus.headdrop";

    private final HeadDropSettings settings;
    private final HeadDropItems items;
    private final HeadDropDrops drops;
    private final HeadDropMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public HeadDropService(
        HeadDropSettings settings,
        HeadDropItems items,
        HeadDropDrops drops,
        HeadDropMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.items = Objects.requireNonNull(items, "items");
        this.drops = Objects.requireNonNull(drops, "drops");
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

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if(!this.settings.enabled()) return;

        Player player = event.getEntity();
        Player killer = player.getKiller();

        if(killer == null || player == killer) return;
        if(!killer.hasPermission(PERMISSION)) return;

        Location location = player.getLocation();
        String skullName = this.settings.nameFormat().replace("<player>", player.getName());

        ItemStack skullDrop = this.items.createSkull(skullName, player.getName());
        this.drops.dropNaturally(location, skullDrop);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if(!this.settings.enabled()) return;

        Block block = event.getBlock();
        if(block.getType() != Material.SKULL) return;

        Skull skull = (Skull) block.getState();
        if(!skull.hasOwner()) return;

        event.setCancelled(true);

        String skullName = this.settings.nameFormat().replace("<player>", skull.getOwner());

        ItemStack skullDrop = this.items.createSkull(skullName, skull.getOwner());

        this.drops.dropNaturally(block.getLocation(), skullDrop);
        block.setType(Material.AIR);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(!this.settings.enabled() || event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if(event.getClickedBlock().getType() != Material.SKULL) return;

        Skull skull = (Skull) event.getClickedBlock().getState();
        if(skull.getOwner() == null) return;

        Player player = event.getPlayer();
        player.sendMessage(this.messages.message(HeadDropMessage.HEAD_DROP_CLICK_MESSAGE)
            .replace("<player>", skull.getOwner()));
    }
}
