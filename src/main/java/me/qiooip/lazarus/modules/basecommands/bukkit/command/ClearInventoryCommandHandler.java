package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class ClearInventoryCommandHandler extends BaseCommandHandler {

    public ClearInventoryCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.clearinventory", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            if(!this.checkConsoleSender(sender)) return;

            Player player = (Player) sender;
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.sendMessage(this.message(BaseCommandMessage.CLEARINVENTORY_MESSAGE_SELF));
            return;
        }

        if(!this.checkPermission(sender, "lazarus.clearinventory.others")) return;

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        target.getInventory().clear();
        target.getInventory().setArmorContents(null);
        target.sendMessage(this.message(BaseCommandMessage.CLEARINVENTORY_MESSAGE_SELF));
        sender.sendMessage(this.message(BaseCommandMessage.CLEARINVENTORY_MESSAGE_OTHERS,
            "<player>", target.getName()));
    }
}
