package me.qiooip.lazarus.modules.staffchat;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatApi;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatBroadcasts;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatFormatter;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatMessages;
import me.qiooip.lazarus.modules.staffchat.bukkit.StaffChatService;
import me.qiooip.lazarus.modules.staffchat.bukkit.command.StaffChatCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Objects;

public final class StaffChatModule implements Module, StaffChatApi {

    private final StaffChatService service;
    private final StaffChatMessages messages;
    private final StaffChatFormatter formatter;
    private final CommandRegistrar commandRegistrar;

    public StaffChatModule(
        StaffChatMessages messages,
        StaffChatBroadcasts broadcasts,
        StaffChatFormatter formatter,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new StaffChatService(messages, broadcasts, listenerRegistrar);
    }

    @Override
    public String name() {
        return "staffchat";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("staffchat", Arrays.asList("sc", "staffc", "schat"),
            new StaffChatCommandHandler(this, this.messages, this.formatter));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void toggleStaffChat(Player player) {
        this.service.toggleStaffChat(player);
    }

    @Override
    public boolean isStaffChatEnabled(Player player) {
        return this.service.isStaffChatEnabled(player);
    }

    @Override
    public void sendStaffChat(Player player, String message) {
        this.service.sendStaffChat(player, message);
    }
}
