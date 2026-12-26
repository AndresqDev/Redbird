package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;

public final class BroadcastRawCommandHandler extends BaseCommandHandler {

    public BroadcastRawCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.broadcastraw", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.message(BaseCommandMessage.BROADCAST_RAW_USAGE));
            return;
        }

        this.context().broadcasts().sendMessage(this.context().text().translate(
            this.context().text().joinArray(args, " ", 1)));
    }
}
