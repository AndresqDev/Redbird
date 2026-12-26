package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;

public final class BroadcastCommandHandler extends BaseCommandHandler {

    public BroadcastCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.broadcast", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.message(BaseCommandMessage.BROADCAST_USAGE));
            return;
        }

        String message = this.context().text().translate(
            this.context().text().joinArray(args, " ", 1));
        this.context().broadcasts().sendMessage(
            this.messages().message(BaseCommandMessage.BROADCAST_PREFIX) + message);
    }
}
