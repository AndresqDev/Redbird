package me.qiooip.lazarus.modules.netherportaltrap.bukkit;

import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapMessage;
import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapMessages;
import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapScheduler;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.Objects;

public final class NetherPortalTrapService implements Listener {

    private final NetherPortalTrapMessages messages;
    private final NetherPortalTrapScheduler scheduler;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public NetherPortalTrapService(
        NetherPortalTrapMessages messages,
        NetherPortalTrapScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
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

    private boolean isInPortal(Player player) {
        return player.getLocation().getBlock().getType() == Material.PORTAL
            && player.getEyeLocation().getBlock().getType() == Material.PORTAL;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(!this.isInPortal(event.getPlayer())) return;
        if(event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block block = event.getClickedBlock();
        if(block.getType() != Material.PORTAL) return;

        boolean sendMessage = false;

        for(int x = -1; x < 2; x++) {
            for(int y = -1; y < 2; y++) {
                for(int z = -1; z < 2; z++) {
                    Block newBlock = block.getRelative(x, y, z);
                    if(newBlock.getType() != Material.PORTAL) continue;

                    sendMessage = true;
                    this.scheduler.sync(() -> event.getPlayer()
                        .sendBlockChange(newBlock.getLocation(), Material.AIR, (byte) 0));
                }
            }
        }

        if(sendMessage) event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(
            NetherPortalTrapMessage.NETHER_PORTAL_TRAP_FIX));
    }
}
