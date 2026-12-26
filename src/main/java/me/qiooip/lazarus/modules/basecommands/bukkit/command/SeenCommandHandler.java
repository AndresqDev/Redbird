package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

public final class SeenCommandHandler extends BaseCommandHandler {

    public SeenCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.seen", false, true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.message(BaseCommandMessage.SEEN_USAGE));
            return;
        }

        OfflinePlayer target = this.context().server().offlinePlayer(args[0]);

        if(target.isOnline()) {
            sender.sendMessage(this.message(BaseCommandMessage.SEEN_ONLINE,
                "<player>", target.getName(),
                "<time>", this.context().text().formatDurationWords(
                    this.context().clock().now() - target.getLastPlayed())));
            return;
        }

        if(!target.hasPlayedBefore()) {
            sender.sendMessage(this.message(BaseCommandMessage.COMMANDS_PLAYER_NOT_FOUND,
                "<player>", args[0]));
            return;
        }

        sender.sendMessage(this.message(BaseCommandMessage.SEEN_MESSAGE,
            "<player>", target.getName(),
            "<time>", this.context().text().formatDurationWords(
                this.context().clock().now() - target.getLastPlayed())));
    }
}
