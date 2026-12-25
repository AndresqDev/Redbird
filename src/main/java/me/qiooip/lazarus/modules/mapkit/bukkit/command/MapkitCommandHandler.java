package me.qiooip.lazarus.modules.mapkit.bukkit.command;

import me.qiooip.lazarus.modules.mapkit.api.MapkitApi;
import me.qiooip.lazarus.modules.mapkit.api.MapkitMessage;
import me.qiooip.lazarus.modules.mapkit.api.MapkitMessages;
import me.qiooip.lazarus.modules.mapkit.api.MapkitServer;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class MapkitCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.mapkit";
    private static final String EDIT_PERMISSION = "lazarus.mapkit.edit";

    private final MapkitApi api;
    private final MapkitMessages messages;
    private final MapkitServer server;

    public MapkitCommandHandler(MapkitApi api, MapkitMessages messages, MapkitServer server) {
        this.api = api;
        this.messages = messages;
        this.server = server;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                MapkitMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                MapkitMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        Player player = (Player) sender;

        if(args.length == 1 && args[0].equalsIgnoreCase("edit")) {
            if(!player.hasPermission(EDIT_PERMISSION)) {
                player.sendMessage(this.messages.prefix() + this.messages.message(
                    MapkitMessage.COMMANDS_NO_PERMISSION));
                return true;
            }

            this.api.setEditingMapkit(player);
        }

        player.openInventory(this.api.getMapkitInventory());
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return MapkitTabCompletion.completePlayers(sender, args, this.server.getOnlinePlayers());
    }
}
