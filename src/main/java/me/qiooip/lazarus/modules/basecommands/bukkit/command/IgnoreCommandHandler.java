package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsProfile;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class IgnoreCommandHandler extends BaseCommandHandler {

    public IgnoreCommandHandler(BaseCommandsContext context) {
        super(context, null, true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.message(BaseCommandMessage.IGNORE_USAGE));
            return;
        }

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        Player player = (Player) sender;

        if(player == target) {
            player.sendMessage(this.message(BaseCommandMessage.IGNORE_CANNOT_IGNORE_SELF));
            return;
        }

        BaseCommandsProfile profile = this.context().profiles().profile(player);

        if(profile.isIgnoring(target)) {
            profile.removeIgnoring(target);
            player.sendMessage(this.message(BaseCommandMessage.IGNORE_DISABLED,
                "<player>", target.getName()));
        } else {
            profile.addIgnoring(target);
            player.sendMessage(this.message(BaseCommandMessage.IGNORE_ENABLED,
                "<player>", target.getName()));
        }
    }
}
