package me.qiooip.lazarus.modules.chat.bukkit.command;

import me.qiooip.lazarus.modules.chat.api.ChatApi;
import me.qiooip.lazarus.modules.chat.api.ChatMessage;
import me.qiooip.lazarus.modules.chat.api.ChatMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

public final class LffCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.lff";

    private final ChatApi api;
    private final ChatMessages messages;

    public LffCommandHandler(ChatApi api, ChatMessages messages) {
        this.api = Objects.requireNonNull(api, "api");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                ChatMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                ChatMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        this.api.performLffCommand((Player) sender);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
