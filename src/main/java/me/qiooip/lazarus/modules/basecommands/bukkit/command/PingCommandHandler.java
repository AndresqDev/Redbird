package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class PingCommandHandler extends BaseCommandHandler {

    public PingCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.ping", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            if(!this.checkConsoleSender(sender)) return;

            Player player = (Player) sender;
            player.sendMessage(this.message(BaseCommandMessage.PING_MESSAGE_SELF,
                "<ping>", String.valueOf(this.context().nms().getPing(player))));
            return;
        }

        if(!this.checkPermission(sender, "lazarus.ping.others")) return;

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        sender.sendMessage(this.message(BaseCommandMessage.PING_MESSAGE_OTHERS,
            "<player>", target.getName(),
            "<ping>", String.valueOf(this.context().nms().getPing(target))));
    }
}
