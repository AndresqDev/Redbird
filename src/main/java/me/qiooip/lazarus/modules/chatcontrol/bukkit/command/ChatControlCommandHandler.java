package me.qiooip.lazarus.modules.chatcontrol.bukkit.command;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessage;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public final class ChatControlCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.chatcontrol";

    private final ChatControlApi api;
    private final ChatControlMessages messages;

    public ChatControlCommandHandler(ChatControlApi api, ChatControlMessages messages) {
        this.api = api;
        this.messages = messages;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                ChatControlMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(args.length == 0) {
            this.messages.usageLines().forEach(sender::sendMessage);
            return true;
        }

        if(args.length == 1) {
            switch(args[0].toLowerCase()) {
                case "mute": {
                    this.api.toggleChat(sender);
                    return true;
                }
                case "clear": {
                    this.api.clearChat(sender);
                    return true;
                }
                default: {
                    this.messages.usageLines().forEach(sender::sendMessage);
                    return true;
                }
            }
        }

        switch(args[0].toLowerCase()) {
            case "delay": {
                this.api.setDelay(sender, args[1]);
                return true;
            }
            case "toggle": {
                if(args[1].equalsIgnoreCase("foundore")) {
                    this.api.toggleFoundOreMessages(sender);
                    return true;
                }

                this.messages.usageLines().forEach(sender::sendMessage);
                return true;
            }
            default: this.messages.usageLines().forEach(sender::sendMessage);
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return ChatControlTabCompletion.completePlayers(sender, args);
    }
}
