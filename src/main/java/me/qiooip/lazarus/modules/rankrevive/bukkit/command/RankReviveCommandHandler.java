package me.qiooip.lazarus.modules.rankrevive.bukkit.command;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveApi;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessage;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessages;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveServer;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public final class RankReviveCommandHandler implements CommandHandler {

    private final RankReviveApi api;
    private final RankReviveMessages messages;
    private final RankReviveServer server;

    public RankReviveCommandHandler(
        RankReviveApi api,
        RankReviveMessages messages,
        RankReviveServer server
    ) {
        this.api = api;
        this.messages = messages;
        this.server = server;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                RankReviveMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        this.server.runAsync(() -> this.run(sender, args));
        return true;
    }

    private void run(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                RankReviveMessage.RANK_REVIVE_USAGE));
            return;
        }

        Player player = (Player) sender;

        OfflinePlayer target = this.server.findOfflinePlayer(args[0]);
        if(!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                RankReviveMessage.COMMANDS_PLAYER_NOT_FOUND).replace("<player>", args[0]));
            return;
        }

        this.api.performCommand(player, target);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return RankReviveTabCompletion.completePlayers(sender, args,
            this.server.getOnlinePlayers());
    }
}
