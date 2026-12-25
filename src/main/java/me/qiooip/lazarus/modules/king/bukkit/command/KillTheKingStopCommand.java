package me.qiooip.lazarus.modules.king.bukkit.command;

import me.qiooip.lazarus.modules.king.api.KingApi;
import me.qiooip.lazarus.modules.king.api.KingBroadcasts;
import me.qiooip.lazarus.modules.king.api.KingMessage;
import me.qiooip.lazarus.modules.king.api.KingMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class KillTheKingStopCommand extends KingSubCommand {

    private final KingBroadcasts broadcasts;

    KillTheKingStopCommand(
        KingApi api,
        KingMessages messages,
        String prefix,
        KingBroadcasts broadcasts
    ) {
        super(api, messages, prefix, "stop", Collections.emptyList(), "lazarus.killtheking.stop");
        this.broadcasts = broadcasts;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(!this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(KingMessage.EXCEPTION_NOT_RUNNING));
            return;
        }

        this.api.stopKillTheKing(false);
        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(KingMessage.STOP_STOPPED)
            .replace("<player>", sender.getName()));
    }
}
