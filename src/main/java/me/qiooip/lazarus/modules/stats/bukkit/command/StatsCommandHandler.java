package me.qiooip.lazarus.modules.stats.bukkit.command;

import me.qiooip.lazarus.modules.stats.api.StatsApi;
import me.qiooip.lazarus.modules.stats.api.StatsMessage;
import me.qiooip.lazarus.modules.stats.api.StatsMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class StatsCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.stats";

    private final StatsApi api;
    private final StatsMessages messages;

    public StatsCommandHandler(StatsApi api, StatsMessages messages) {
        this.api = api;
        this.messages = messages;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                StatsMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                StatsMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        Player player = (Player) sender;

        if(args.length == 0) {
            this.api.openStatsInventory(player, player);
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);

        if(target == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                StatsMessage.COMMANDS_PLAYER_NOT_ONLINE).replace("<player>", args[0]));
            return true;
        }

        this.api.openStatsInventory(player, target);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return StatsTabCompletion.completePlayers(sender, args);
    }
}
