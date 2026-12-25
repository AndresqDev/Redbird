package me.qiooip.lazarus.modules.inventory.bukkit.command;

import me.qiooip.lazarus.modules.inventory.api.InventoryApi;
import me.qiooip.lazarus.modules.inventory.api.InventoryMessage;
import me.qiooip.lazarus.modules.inventory.api.InventoryMessages;
import me.qiooip.lazarus.modules.inventory.api.InventoryServer;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class InvseeCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.invsee";

    private final InventoryApi api;
    private final InventoryMessages messages;
    private final InventoryServer server;

    public InvseeCommandHandler(InventoryApi api, InventoryMessages messages, InventoryServer server) {
        this.api = api;
        this.messages = messages;
        this.server = server;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                InventoryMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                InventoryMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        Player player = (Player) sender;

        if(args.length == 0) {
            player.sendMessage(this.messages.prefix() + this.messages.message(InventoryMessage.INVSEE_USAGE));
            return true;
        }

        Player target = this.server.getPlayer(args[0]);

        if(target == null) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                InventoryMessage.COMMANDS_PLAYER_NOT_ONLINE).replace("<player>", args[0]));
            return true;
        }

        this.api.openInvseeInventory(player, target);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return InventoryTabCompletion.completePlayers(sender, args);
    }
}
