package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class TeleportCommandHandler extends BaseCommandHandler {

    public TeleportCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.teleport", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(args.length == 0) {
            player.sendMessage(this.message(BaseCommandMessage.TELEPORT_USAGE));
            return;
        }

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        if(player.teleport(target)) {
            player.sendMessage(this.message(BaseCommandMessage.TELEPORT_MESSAGE,
                "<player>", target.getName()));
        }
    }
}
