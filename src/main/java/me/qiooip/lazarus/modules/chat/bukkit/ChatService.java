package me.qiooip.lazarus.modules.chat.bukkit;

import me.qiooip.lazarus.modules.chat.api.ChatApi;
import me.qiooip.lazarus.modules.chat.api.ChatBroadcasts;
import me.qiooip.lazarus.modules.chat.api.ChatCooldown;
import me.qiooip.lazarus.modules.chat.api.ChatColors;
import me.qiooip.lazarus.modules.chat.api.ChatFaction;
import me.qiooip.lazarus.modules.chat.api.ChatFactions;
import me.qiooip.lazarus.modules.chat.api.ChatMessage;
import me.qiooip.lazarus.modules.chat.api.ChatMessages;
import me.qiooip.lazarus.modules.chat.api.ChatProfile;
import me.qiooip.lazarus.modules.chat.api.ChatProfiles;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import me.qiooip.lazarus.modules.chat.api.ChatServer;
import me.qiooip.lazarus.modules.chat.api.ChatSettings;
import me.qiooip.lazarus.modules.chat.api.ChatTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Objects;

public final class ChatService implements ChatApi, Listener {

    private static final String CHAT_COLOR_PERMISSION = "lazarus.chat.color";
    private static final String STAFF_PERMISSION = "lazarus.staff";
    private static final String LFF_COOLDOWN = "LFF";

    private final ChatSettings settings;
    private final ChatMessages messages;
    private final ChatRanks ranks;
    private final ChatColors colors;
    private final ChatFactions factions;
    private final ChatProfiles profiles;
    private final ChatServer server;
    private final ChatBroadcasts broadcasts;
    private final ChatTimers timers;
    private final ListenerRegistrar listenerRegistrar;
    private boolean started;

    public ChatService(
        ChatSettings settings,
        ChatMessages messages,
        ChatRanks ranks,
        ChatColors colors,
        ChatFactions factions,
        ChatProfiles profiles,
        ChatServer server,
        ChatBroadcasts broadcasts,
        ChatTimers timers,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.ranks = Objects.requireNonNull(ranks, "ranks");
        this.colors = Objects.requireNonNull(colors, "colors");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.server = Objects.requireNonNull(server, "server");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        if(this.started) return;

        this.listenerRegistrar.register(this);
        this.started = true;
    }

    public void stop() {
        if(!this.started) return;

        this.listenerRegistrar.unregister(this);
        this.started = false;
    }

    @Override
    public String prefix(Player player) {
        return this.ranks.prefix(player);
    }

    @Override
    public void performLffCommand(Player player) {
        if(this.factions.getPlayerFaction(player) != null) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                ChatMessage.LFF_COMMAND_ALREADY_IN_FACTION));
            return;
        }

        ChatCooldown timer = this.timers.cooldown();

        if(timer.isActive(player, LFF_COOLDOWN)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                ChatMessage.LFF_COMMAND_COOLDOWN).replace("<seconds>",
                timer.getTimeLeft(player, LFF_COOLDOWN)));
            return;
        }

        String rankPrefix = this.ranks.prefix(player);

        this.messages.lffCommandMessage().forEach(line -> this.broadcasts.send(line
            .replace("<player>", player.getName())
            .replace("<rankPrefix>", rankPrefix)));

        timer.activate(player, LFF_COOLDOWN, this.settings.lffCommandCooldown(),
            this.messages.prefix() + this.messages.message(ChatMessage.LFF_COMMAND_COOLDOWN_EXPIRED));
    }

    private String getPlayerDisplayName(Player player) {
        if(this.settings.usePlayerDisplayName()) {
            return player.getDisplayName();
        }

        return this.colors.translate(this.ranks.tag(player) + this.ranks.prefix(player)
            + this.ranks.nameColor(player) + player.getName() + this.ranks.suffix(player));
    }

    private String getChatMessage(ChatFaction playerFaction, CommandSender recipient,
                                  String displayName, String chatColor, String message) {
        if(playerFaction == null) {
            return this.settings.chatFormat().replace("<displayName>", displayName) + chatColor + message;
        }

        return this.settings.chatFormatWithFaction()
            .replace("<faction>", playerFaction.name(recipient))
            .replace("<displayName>", displayName) + chatColor + message;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        if(!this.settings.chatFormatEnabled()) return;

        event.setCancelled(true);

        Player player = event.getPlayer();
        ChatFaction faction = this.factions.getPlayerFaction(player);

        String displayName = this.getPlayerDisplayName(player);
        String chatColor = this.colors.translate(this.ranks.chatColor(player));

        String message = player.hasPermission(CHAT_COLOR_PERMISSION)
            ? this.colors.translate(event.getMessage())
            : event.getMessage();

        this.server.consoleSender().sendMessage(this.getChatMessage(faction,
            this.server.consoleSender(), displayName, chatColor, message));

        event.getRecipients().forEach(recipient -> {
            ChatProfile profile = this.profiles.getProfile(recipient);

            if((player != recipient && !player.hasPermission(STAFF_PERMISSION) && !profile.isPublicChat())
                || profile.isIgnoring(player)) return;

            recipient.sendMessage(this.getChatMessage(faction, recipient, displayName, chatColor, message));
        });
    }
}
