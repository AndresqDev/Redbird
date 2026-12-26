package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class KickallCommandHandler extends BaseCommandHandler {

    public KickallCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.kickall", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.message(BaseCommandMessage.KICKALL_USAGE));
            return;
        }

        String reason = this.context().text().translate(
            "&c" + this.context().text().joinArray(args, " ", 1));
        this.context().combatLoggers().setKickAll(true);

        this.context().server().onlinePlayers().stream()
            .filter(player -> !player.hasPermission("lazarus.staff"))
            .forEach(player -> {
                if(!this.context().events().callKick(player, reason)) {
                    player.kickPlayer(reason);
                }
            });

        this.context().combatLoggers().setKickAll(false);

        this.context().broadcasts().sendMessage(this.message(
            BaseCommandMessage.KICKALL_STAFF_MESSAGE,
            "<player>", sender.getName(), "<reason>", reason));
    }
}
