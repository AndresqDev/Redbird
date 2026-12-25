package me.qiooip.lazarus.modules.messaging.bukkit.command;

import me.qiooip.lazarus.modules.messaging.api.MessagingApi;
import me.qiooip.lazarus.modules.messaging.api.MessagingFormatter;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessage;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessages;
import me.qiooip.lazarus.modules.messaging.api.MessagingServer;
import me.qiooip.lazarus.modules.messaging.api.MessagingVanish;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public final class MessageCommandHandler implements CommandHandler {

    private final MessagingApi api;
    private final MessagingMessages messages;
    private final MessagingFormatter formatter;
    private final MessagingServer server;
    private final MessagingVanish vanish;

    public MessageCommandHandler(
        MessagingApi api,
        MessagingMessages messages,
        MessagingFormatter formatter,
        MessagingServer server,
        MessagingVanish vanish
    ) {
        this.api = api;
        this.messages = messages;
        this.formatter = formatter;
        this.server = server;
        this.vanish = vanish;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                MessagingMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(args.length <= 1) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(MessagingMessage.MESSAGE_USAGE));
            return true;
        }

        Player target = this.server.getPlayer(args[0]);

        if(target == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                MessagingMessage.COMMANDS_PLAYER_NOT_ONLINE).replace("<player>", args[0]));
            return true;
        }

        Player player = (Player) sender;

        if(!player.hasPermission("lazarus.staff") && this.vanish.isVanished(target)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                MessagingMessage.COMMANDS_PLAYER_NOT_ONLINE).replace("<player>", target.getName()));
            return true;
        }

        this.api.sendMessage(player, target, this.formatter.joinArguments(args, " ", 2));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return MessagingTabCompletion.completePlayers(sender, args);
    }
}
