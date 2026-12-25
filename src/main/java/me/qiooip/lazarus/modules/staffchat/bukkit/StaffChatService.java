package me.qiooip.lazarus.modules.staffchat.bukkit;

import me.qiooip.lazarus.modules.staffchat.api.StaffChatApi;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatBroadcasts;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatMessages;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class StaffChatService implements StaffChatApi, Listener {

    private static final String PERMISSION = "lazarus.staffchat";

    private final StaffChatMessages messages;
    private final StaffChatBroadcasts broadcasts;
    private final ListenerRegistrar listenerRegistrar;
    private final Set<UUID> staffChat = new HashSet<>();

    private boolean listenerRegistered;

    public StaffChatService(
        StaffChatMessages messages,
        StaffChatBroadcasts broadcasts,
        ListenerRegistrar listenerRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.staffChat.clear();

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @Override
    public void toggleStaffChat(Player player) {
        if(this.isStaffChatEnabled(player)) {
            this.staffChat.remove(player.getUniqueId());
            player.sendMessage(this.messages.prefix() + this.messages.disabled());
            return;
        }

        this.staffChat.add(player.getUniqueId());
        player.sendMessage(this.messages.prefix() + this.messages.enabled());
    }

    @Override
    public boolean isStaffChatEnabled(Player player) {
        return this.staffChat.contains(player.getUniqueId());
    }

    @Override
    public void sendStaffChat(Player player, String message) {
        this.broadcasts.sendStaffMessage(this.messages.format()
            .replace("<player>", player.getName())
            .replace("<message>", message));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if(!this.isStaffChatEnabled(player)) return;

        if(!player.hasPermission(PERMISSION)) {
            this.staffChat.remove(player.getUniqueId());
            return;
        }

        event.setCancelled(true);
        this.sendStaffChat(player, event.getMessage());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.staffChat.remove(event.getPlayer().getUniqueId());
    }
}
