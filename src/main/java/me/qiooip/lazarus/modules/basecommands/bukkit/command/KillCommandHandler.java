package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class KillCommandHandler extends BaseCommandHandler {

    public KillCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.kill", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.message(BaseCommandMessage.KILL_USAGE));
            return;
        }

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        this.context().vitals().setHealth(target, 0.0D);
        target.sendMessage(this.message(BaseCommandMessage.KILL_MESSAGE_SELF,
            "<player>", sender.getName()));
        sender.sendMessage(this.message(BaseCommandMessage.KILL_MESSAGE_OTHERS,
            "<player>", target.getName()));
    }
}
