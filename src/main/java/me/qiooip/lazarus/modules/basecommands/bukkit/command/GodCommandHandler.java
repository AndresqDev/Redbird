package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class GodCommandHandler extends BaseCommandHandler {

    public GodCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.god", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            if(!this.checkConsoleSender(sender)) return;

            Player player = (Player) sender;
            this.context().nms().toggleInvulnerable(player);
            player.sendMessage(this.message(this.context().nms().isInvulnerable(player)
                ? BaseCommandMessage.GOD_SELF_ENABLED
                : BaseCommandMessage.GOD_SELF_DISABLED));
            return;
        }

        if(!this.checkPermission(sender, "lazarus.god.others")) return;

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        this.context().nms().toggleInvulnerable(target);
        target.sendMessage(this.message(this.context().nms().isInvulnerable(target)
            ? BaseCommandMessage.GOD_SELF_ENABLED
            : BaseCommandMessage.GOD_SELF_DISABLED));
        sender.sendMessage(this.message(this.context().nms().isInvulnerable(target)
            ? BaseCommandMessage.GOD_OTHERS_ENABLED
            : BaseCommandMessage.GOD_OTHERS_DISABLED,
            "<player>", target.getName()));
    }
}
