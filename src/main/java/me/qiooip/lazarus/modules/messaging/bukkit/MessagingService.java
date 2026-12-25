package me.qiooip.lazarus.modules.messaging.bukkit;

import me.qiooip.lazarus.modules.messaging.api.MessagingApi;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessage;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessages;
import me.qiooip.lazarus.modules.messaging.api.MessagingPrefix;
import me.qiooip.lazarus.modules.messaging.api.MessagingServer;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class MessagingService implements MessagingApi, Listener {

    private final ProfilesApi profiles;
    private final MessagingMessages messages;
    private final MessagingPrefix prefix;
    private final MessagingServer server;
    private final ListenerRegistrar listenerRegistrar;
    private final Map<UUID, UUID> replies = new HashMap<>();
    private final Set<UUID> socialSpy = new HashSet<>();

    private boolean listenerRegistered;

    public MessagingService(
        ProfilesApi profiles,
        MessagingMessages messages,
        MessagingPrefix prefix,
        MessagingServer server,
        ListenerRegistrar listenerRegistrar
    ) {
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.prefix = Objects.requireNonNull(prefix, "prefix");
        this.server = Objects.requireNonNull(server, "server");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.replies.clear();
        this.socialSpy.clear();

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @Override
    public void sendMessage(Player sender, Player target, String message) {
        if(!this.isIgnoring(sender, target, message)) {
            this.sendMessageToBoth(sender, target, message);
        }
    }

    @Override
    public void sendReplyMessage(Player sender, String message) {
        Player target = this.server.getPlayer(this.replies.get(sender.getUniqueId()));

        if(target == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                MessagingMessage.REPLY_NOBODY_TO_REPLY));
            this.replies.remove(sender.getUniqueId());
            return;
        }

        this.sendMessage(sender, target, message);
    }

    private void sendMessageToBoth(Player sender, Player target, String message) {
        this.replies.put(sender.getUniqueId(), target.getUniqueId());
        this.replies.put(target.getUniqueId(), sender.getUniqueId());

        sender.sendMessage(this.messages.message(MessagingMessage.MESSAGE_SEND_FORMAT)
            .replace("<rankPrefix>", this.prefix.prefix(target))
            .replace("<player>", target.getName()) + message);

        target.sendMessage(this.messages.message(MessagingMessage.MESSAGE_RECEIVE_FORMAT)
            .replace("<rankPrefix>", this.prefix.prefix(sender))
            .replace("<player>", sender.getName()) + message);

        this.socialSpy.stream().map(this.server::getPlayer).forEach(staff -> staff.sendMessage(
            this.messages.message(MessagingMessage.SOCIAL_SPY_MESSAGE_FORMAT)
                .replace("<sender>", sender.getName())
                .replace("<target>", target.getName())
                .replace("<message>", message)));
    }

    private boolean isIgnoring(Player sender, Player target, String message) {
        Userdata data = this.profiles.getUserdata(target);

        if(!data.getSettings().isMessages()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                MessagingMessage.MESSAGE_MESSAGES_DISABLED).replace("<player>", target.getName()));
            return true;
        }

        if(data.isIgnoring(sender)) {
            sender.sendMessage(this.messages.message(MessagingMessage.MESSAGE_SEND_FORMAT)
                .replace("<rankPrefix>", this.prefix.prefix(target))
                .replace("<player>", target.getName()) + message);
            return true;
        }

        if(data.getSettings().isSounds()) {
            target.playSound(target.getLocation(), Sound.NOTE_PIANO, 1.0F, 1.0F);
        }

        return false;
    }

    @Override
    public void toggleSocialSpy(Player player) {
        if(this.isSocialSpying(player)) {
            this.socialSpy.remove(player.getUniqueId());
            player.sendMessage(this.messages.prefix() + this.messages.message(
                MessagingMessage.SOCIAL_SPY_DISABLED));
            return;
        }

        this.socialSpy.add(player.getUniqueId());
        player.sendMessage(this.messages.prefix() + this.messages.message(
            MessagingMessage.SOCIAL_SPY_ENABLED));
    }

    @Override
    public boolean isSocialSpying(Player player) {
        return this.socialSpy.contains(player.getUniqueId());
    }

    @Override
    public void toggleMessages(Player player) {
        Userdata data = this.profiles.getUserdata(player);
        data.getSettings().setMessages(!data.getSettings().isMessages());

        player.sendMessage(this.messages.prefix() + this.messages.message(data.getSettings().isMessages()
            ? MessagingMessage.TOGGLE_MESSAGES_TOGGLED_ON : MessagingMessage.TOGGLE_MESSAGES_TOGGLED_OFF));
    }

    @Override
    public void toggleSounds(Player player) {
        Userdata data = this.profiles.getUserdata(player);
        data.getSettings().setSounds(!data.getSettings().isSounds());

        player.sendMessage(this.messages.prefix() + this.messages.message(data.getSettings().isSounds()
            ? MessagingMessage.TOGGLE_SOUNDS_TOGGLED_ON : MessagingMessage.TOGGLE_SOUNDS_TOGGLED_OFF));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.replies.remove(event.getPlayer().getUniqueId());
        this.socialSpy.remove(event.getPlayer().getUniqueId());
    }
}
