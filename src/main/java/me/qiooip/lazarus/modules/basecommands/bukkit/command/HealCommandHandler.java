package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class HealCommandHandler extends BaseCommandHandler {

    public HealCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.heal", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            if(!this.checkConsoleSender(sender)) return;

            Player player = (Player) sender;
            this.context().vitals().setHealth(player, this.context().vitals().maxHealth(player));
            player.sendMessage(this.message(BaseCommandMessage.HEAL_MESSAGE_SELF));
            return;
        }

        if(!this.checkPermission(sender, "lazarus.heal.others")) return;

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        this.context().vitals().setHealth(target, this.context().vitals().maxHealth(target));
        target.sendMessage(this.message(BaseCommandMessage.HEAL_MESSAGE_SELF));
        sender.sendMessage(this.message(BaseCommandMessage.HEAL_MESSAGE_OTHERS,
            "<player>", target.getName()));
    }
}
