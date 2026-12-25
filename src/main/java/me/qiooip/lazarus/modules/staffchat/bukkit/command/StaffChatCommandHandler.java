package me.qiooip.lazarus.modules.staffchat.bukkit.command;

import me.qiooip.lazarus.modules.staffchat.api.StaffChatApi;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatFormatter;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class StaffChatCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.staffchat";

    private final StaffChatApi api;
    private final StaffChatMessages messages;
    private final StaffChatFormatter formatter;

    public StaffChatCommandHandler(
        StaffChatApi api,
        StaffChatMessages messages,
        StaffChatFormatter formatter
    ) {
        this.api = api;
        this.messages = messages;
        this.formatter = formatter;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsForPlayersOnly());
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsNoPermission());
            return true;
        }

        Player player = (Player) sender;

        if(args.length == 0) {
            this.api.toggleStaffChat(player);
            return true;
        }

        this.api.sendStaffChat(player, this.formatter.joinArguments(args, " ", 1));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return StaffChatTabCompletion.completePlayers(sender, args);
    }
}
