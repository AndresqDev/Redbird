package me.qiooip.lazarus.modules.filter.bukkit.command;

import me.qiooip.lazarus.modules.filter.api.FilterApi;
import me.qiooip.lazarus.modules.filter.api.FilterMessage;
import me.qiooip.lazarus.modules.filter.api.FilterMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FilterCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.filter";

    private final FilterApi api;
    private final FilterMessages messages;

    public FilterCommandHandler(FilterApi api, FilterMessages messages) {
        this.api = api;
        this.messages = messages;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                FilterMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                FilterMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        Player player = (Player) sender;

        if(args.length == 0) {
            this.messages.usageLines().forEach(player::sendMessage);
            return true;
        }

        if(args.length == 1) {
            switch(args[0].toLowerCase()) {
                case "list": {
                    this.api.listFilter(player);
                    return true;
                }
                case "toggle": {
                    this.api.toggleFilter(player);
                    return true;
                }
                case "clear": {
                    this.api.clearFilter(player);
                    return true;
                }
                default: {
                    this.messages.usageLines().forEach(player::sendMessage);
                    return true;
                }
            }
        }

        switch(args[0].toLowerCase()) {
            case "add": {
                this.api.addItem(player, args[1]);
                return true;
            }
            case "remove": {
                this.api.removeItem(player, args[1]);
                return true;
            }
            default: this.messages.usageLines().forEach(player::sendMessage);
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return FilterTabCompletion.completePlayers(sender, args);
    }
}
