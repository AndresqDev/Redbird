package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class TeleportHereCommandHandler extends BaseCommandHandler {

    public TeleportHereCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.teleporthere", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(args.length == 0) {
            player.sendMessage(this.message(BaseCommandMessage.TELEPORT_HERE_USAGE));
            return;
        }

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        if(!target.teleport(player)) return;

        target.sendMessage(this.message(BaseCommandMessage.TELEPORT_MESSAGE,
            "<player>", player.getName()));
        player.sendMessage(this.message(BaseCommandMessage.TELEPORT_HERE_MESSAGE,
            "<player>", target.getName()));
    }
}
