package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class FlyCommandHandler extends BaseCommandHandler {

    public FlyCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.fly", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            if(!this.checkConsoleSender(sender)) return;

            Player player = (Player) sender;
            player.setAllowFlight(!player.getAllowFlight());
            player.sendMessage(this.message(player.getAllowFlight()
                ? BaseCommandMessage.FLY_SELF_ENABLED
                : BaseCommandMessage.FLY_SELF_DISABLED));
            return;
        }

        if(!this.checkPermission(sender, "lazarus.fly.others")) return;

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        target.setAllowFlight(!target.getAllowFlight());
        target.sendMessage(this.message(target.getAllowFlight()
            ? BaseCommandMessage.FLY_SELF_ENABLED
            : BaseCommandMessage.FLY_SELF_DISABLED));
        sender.sendMessage(this.message(target.getAllowFlight()
            ? BaseCommandMessage.FLY_OTHERS_ENABLED
            : BaseCommandMessage.FLY_OTHERS_DISABLED,
            "<player>", target.getName()));
    }
}
