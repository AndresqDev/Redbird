package me.qiooip.lazarus.modules.chatcontrol;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlBroadcasts;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlCooldowns;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlFormatter;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessages;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlServer;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlSettings;
import me.qiooip.lazarus.modules.chatcontrol.bukkit.ChatControlService;
import me.qiooip.lazarus.modules.chatcontrol.bukkit.command.ChatControlCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.Objects;

public final class ChatControlModule implements Module, ChatControlApi {

    private final ChatControlService service;
    private final ChatControlMessages messages;
    private final CommandRegistrar commandRegistrar;

    public ChatControlModule(
        ChatControlSettings settings,
        ChatControlMessages messages,
        ChatControlFormatter formatter,
        ChatControlBroadcasts broadcasts,
        ChatControlServer server,
        ChatControlCooldowns cooldowns,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new ChatControlService(settings, messages, formatter, broadcasts, server, cooldowns,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "chatcontrol";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("chat", Collections.emptyList(),
            new ChatControlCommandHandler(this, this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void toggleChat(CommandSender sender) {
        this.service.toggleChat(sender);
    }

    @Override
    public void setDelay(CommandSender sender, String time) {
        this.service.setDelay(sender, time);
    }

    @Override
    public void toggleFoundOreMessages(CommandSender sender) {
        this.service.toggleFoundOreMessages(sender);
    }

    @Override
    public void clearChat(CommandSender sender) {
        this.service.clearChat(sender);
    }

    @Override
    public boolean isShowFoundOre() {
        return this.service.isShowFoundOre();
    }
}
