package me.qiooip.lazarus.modules.restore.bukkit.command;

import me.qiooip.lazarus.modules.restore.api.RestoreApi;
import me.qiooip.lazarus.modules.restore.api.RestoreMessage;
import me.qiooip.lazarus.modules.restore.api.RestoreMessages;
import me.qiooip.lazarus.modules.restore.api.RestorePlayers;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

public final class InventoryRestoreCommand implements CommandHandler {

    private final RestoreApi api;
    private final RestoreMessages messages;
    private final RestorePlayers players;

    public InventoryRestoreCommand(RestoreApi api, RestoreMessages messages, RestorePlayers players) {
        this.api = Objects.requireNonNull(api, "api");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.players = Objects.requireNonNull(players, "players");
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(RestoreMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission("lazarus.invrestore")) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(RestoreMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(RestoreMessage.INVENTORY_RESTORE_USAGE));
            return true;
        }

        Player target = this.players.findOnline(args[0]);

        if(target == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(RestoreMessage.COMMANDS_PLAYER_NOT_ONLINE)
                .replace("<player>", args[0]));
            return true;
        }

        this.api.openRestoreInventory((Player) sender, target);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
