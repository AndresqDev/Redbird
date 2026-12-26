package me.qiooip.lazarus.modules.chat;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.chat.api.ChatApi;
import me.qiooip.lazarus.modules.chat.api.ChatBroadcasts;
import me.qiooip.lazarus.modules.chat.api.ChatColors;
import me.qiooip.lazarus.modules.chat.api.ChatFactions;
import me.qiooip.lazarus.modules.chat.api.ChatMessages;
import me.qiooip.lazarus.modules.chat.api.ChatProfiles;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import me.qiooip.lazarus.modules.chat.api.ChatServer;
import me.qiooip.lazarus.modules.chat.api.ChatSettings;
import me.qiooip.lazarus.modules.chat.api.ChatTimers;
import me.qiooip.lazarus.modules.chat.bukkit.ChatService;
import me.qiooip.lazarus.modules.chat.bukkit.command.LffCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class ChatModule implements Module, ChatApi {

    private final ChatService service;
    private final ChatMessages messages;
    private final CommandRegistrar commandRegistrar;

    public ChatModule(
        ChatSettings settings,
        ChatMessages messages,
        ChatRanks ranks,
        ChatColors colors,
        ChatFactions factions,
        ChatProfiles profiles,
        ChatServer server,
        ChatBroadcasts broadcasts,
        ChatTimers timers,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new ChatService(settings, messages, ranks, colors, factions, profiles,
            server, broadcasts, timers, listenerRegistrar);
    }

    @Override
    public String name() {
        return "chat";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("lff", Collections.emptyList(),
            new LffCommandHandler(this, this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public String prefix(Player player) {
        return this.service.prefix(player);
    }

    @Override
    public void performLffCommand(Player player) {
        this.service.performLffCommand(player);
    }
}
