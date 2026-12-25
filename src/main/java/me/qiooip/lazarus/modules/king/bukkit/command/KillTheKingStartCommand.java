package me.qiooip.lazarus.modules.king.bukkit.command;

import me.qiooip.lazarus.modules.king.api.KingApi;
import me.qiooip.lazarus.modules.king.api.KingMessage;
import me.qiooip.lazarus.modules.king.api.KingMessages;
import me.qiooip.lazarus.modules.king.api.KingPlayers;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class KillTheKingStartCommand extends KingSubCommand {

    private final KingPlayers players;

    KillTheKingStartCommand(
        KingApi api,
        KingMessages messages,
        String prefix,
        KingPlayers players
    ) {
        super(api, messages, prefix, "start", Collections.emptyList(), "lazarus.killtheking.start");
        this.players = players;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(KingMessage.START_USAGE));
            return;
        }

        if(this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(KingMessage.EXCEPTION_ALREADY_RUNNING));
            return;
        }

        Player target = this.players.findOnline(args[0]);

        if(target == null) {
            sender.sendMessage(this.prefix + this.messages.message(KingMessage.COMMANDS_PLAYER_NOT_ONLINE)
                .replace("<player>", args[0]));
            return;
        }

        this.api.startKillTheKing(target);
    }
}
