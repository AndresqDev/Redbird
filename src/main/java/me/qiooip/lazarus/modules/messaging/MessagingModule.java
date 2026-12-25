package me.qiooip.lazarus.modules.messaging;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.messaging.api.MessagingApi;
import me.qiooip.lazarus.modules.messaging.api.MessagingFormatter;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessages;
import me.qiooip.lazarus.modules.messaging.api.MessagingPrefix;
import me.qiooip.lazarus.modules.messaging.api.MessagingServer;
import me.qiooip.lazarus.modules.messaging.api.MessagingVanish;
import me.qiooip.lazarus.modules.messaging.bukkit.MessagingService;
import me.qiooip.lazarus.modules.messaging.bukkit.command.MessageCommandHandler;
import me.qiooip.lazarus.modules.messaging.bukkit.command.ReplyCommandHandler;
import me.qiooip.lazarus.modules.messaging.bukkit.command.SocialSpyCommandHandler;
import me.qiooip.lazarus.modules.messaging.bukkit.command.ToggleMessagesCommandHandler;
import me.qiooip.lazarus.modules.messaging.bukkit.command.ToggleSoundsCommandHandler;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

public final class MessagingModule implements Module, MessagingApi {

    private final MessagingService service;
    private final MessagingMessages messages;
    private final MessagingFormatter formatter;
    private final MessagingServer server;
    private final MessagingVanish vanish;
    private final CommandRegistrar commandRegistrar;

    public MessagingModule(
        ProfilesApi profiles,
        MessagingMessages messages,
        MessagingPrefix prefix,
        MessagingFormatter formatter,
        MessagingServer server,
        MessagingVanish vanish,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.server = Objects.requireNonNull(server, "server");
        this.vanish = Objects.requireNonNull(vanish, "vanish");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new MessagingService(profiles, messages, prefix, server, listenerRegistrar);
    }

    @Override
    public String name() {
        return "messaging";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("message", Arrays.asList("msg", "m", "tell"),
            new MessageCommandHandler(this, this.messages, this.formatter, this.server, this.vanish));
        this.commandRegistrar.register("reply", Collections.singletonList("r"),
            new ReplyCommandHandler(this, this.messages, this.formatter));
        this.commandRegistrar.register("socialspy", Collections.singletonList("chatspy"),
            new SocialSpyCommandHandler(this, this.messages));
        this.commandRegistrar.register("togglemessages", Arrays.asList("togglemsg", "tmsg", "togglepm", "tpm"),
            new ToggleMessagesCommandHandler(this, this.messages));
        this.commandRegistrar.register("togglesounds", Collections.singletonList("tsounds"),
            new ToggleSoundsCommandHandler(this, this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void sendMessage(Player sender, Player target, String message) {
        this.service.sendMessage(sender, target, message);
    }

    @Override
    public void sendReplyMessage(Player sender, String message) {
        this.service.sendReplyMessage(sender, message);
    }

    @Override
    public void toggleSocialSpy(Player player) {
        this.service.toggleSocialSpy(player);
    }

    @Override
    public boolean isSocialSpying(Player player) {
        return this.service.isSocialSpying(player);
    }

    @Override
    public void toggleMessages(Player player) {
        this.service.toggleMessages(player);
    }

    @Override
    public void toggleSounds(Player player) {
        this.service.toggleSounds(player);
    }
}
