package me.qiooip.lazarus.modules.messaging.bukkit.command;

import me.qiooip.lazarus.modules.messaging.api.MessagingApi;
import me.qiooip.lazarus.modules.messaging.api.MessagingFormatter;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessage;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public final class ReplyCommandHandler implements CommandHandler {

    private final MessagingApi api;
    private final MessagingMessages messages;
    private final MessagingFormatter formatter;

    public ReplyCommandHandler(
        MessagingApi api,
        MessagingMessages messages,
        MessagingFormatter formatter
    ) {
        this.api = api;
        this.messages = messages;
        this.formatter = formatter;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                MessagingMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(MessagingMessage.REPLY_USAGE));
            return true;
        }

        this.api.sendReplyMessage((Player) sender, this.formatter.joinArguments(args, " ", 1));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return MessagingTabCompletion.completePlayers(sender, args);
    }
}
