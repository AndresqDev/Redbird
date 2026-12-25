package me.qiooip.lazarus.modules.chatcontrol.bukkit;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlBroadcasts;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlCooldowns;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlFormatter;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessage;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessages;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlServer;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Objects;

public final class ChatControlService implements ChatControlApi, Listener {

    private static final String COOLDOWN_NAME = "CHAT";

    private final ChatControlMessages messages;
    private final ChatControlFormatter formatter;
    private final ChatControlBroadcasts broadcasts;
    private final ChatControlServer server;
    private final ChatControlCooldowns cooldowns;
    private final ListenerRegistrar listenerRegistrar;

    private boolean showFoundOre = true;
    private boolean muted;
    private int delay;
    private boolean listenerRegistered;

    public ChatControlService(
        ChatControlSettings settings,
        ChatControlMessages messages,
        ChatControlFormatter formatter,
        ChatControlBroadcasts broadcasts,
        ChatControlServer server,
        ChatControlCooldowns cooldowns,
        ListenerRegistrar listenerRegistrar
    ) {
        Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.server = Objects.requireNonNull(server, "server");
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.delay = settings.defaultDelay();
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

    @Override
    public void toggleChat(CommandSender sender) {
        if(this.muted) {
            this.muted = false;
            this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(
                ChatControlMessage.CHAT_UNMUTED).replace("<player>", sender.getName()));
            return;
        }

        this.muted = true;
        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(
            ChatControlMessage.CHAT_MUTED).replace("<player>", sender.getName()));
    }

    @Override
    public void setDelay(CommandSender sender, String time) {
        int duration = this.formatter.parseSeconds(time);

        if(duration == -1) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                ChatControlMessage.COMMANDS_INVALID_DURATION));
            return;
        }

        this.delay = duration;

        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(
            ChatControlMessage.CHAT_DELAY_BROADCAST)
            .replace("<delay>", this.formatter.formatDurationWords(this.delay * 1000L)));
    }

    @Override
    public void toggleFoundOreMessages(CommandSender sender) {
        if(this.showFoundOre) {
            this.showFoundOre = false;
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                ChatControlMessage.CHAT_FOUNDORE_DISABLED));
            return;
        }

        this.showFoundOre = true;
        sender.sendMessage(this.messages.prefix() + this.messages.message(
            ChatControlMessage.CHAT_FOUNDORE_ENABLED));
    }

    @Override
    public void clearChat(CommandSender sender) {
        for(Player player : this.server.getOnlinePlayers()) {
            if(player.hasPermission("lazarus.chatcontrol.clear.bypass")) continue;

            for(int i = 0; i < 100; i++) {
                player.sendMessage("\n");
            }
        }

        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(
            ChatControlMessage.CHAT_CLEAR_BROADCAST).replace("<player>", sender.getName()));
    }

    @Override
    public boolean isShowFoundOre() {
        return this.showFoundOre;
    }

    @EventHandler(ignoreCancelled = true)
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        if(this.muted && !player.hasPermission("lazarus.chatcontrol.mute.bypass")) {
            event.setCancelled(true);
            player.sendMessage(this.messages.prefix() + this.messages.message(
                ChatControlMessage.CHAT_EVENT_MUTED_MESSAGE));
        } else if(this.delay > 0 && !player.hasPermission("lazarus.chatcontrol.delay.bypass")) {
            if(this.cooldowns.isActive(player, COOLDOWN_NAME)) {
                event.setCancelled(true);
                player.sendMessage(this.messages.prefix() + this.messages.message(
                    ChatControlMessage.CHAT_COOLDOWN_MESSAGE).replace("<seconds>",
                    this.cooldowns.getTimeLeft(player, COOLDOWN_NAME)));
                return;
            }

            this.cooldowns.activate(player, COOLDOWN_NAME, this.delay);
        }
    }
}
