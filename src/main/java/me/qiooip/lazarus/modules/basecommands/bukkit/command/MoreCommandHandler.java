package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class MoreCommandHandler extends BaseCommandHandler {

    public MoreCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.more", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        ItemStack item = player.getItemInHand();

        if(item == null || item.getType() == Material.AIR) {
            player.sendMessage(this.message(BaseCommandMessage.ITEMS_NOT_HOLDING));
            return;
        }

        player.getItemInHand().setAmount(64);
        player.sendMessage(this.message(BaseCommandMessage.MORE_COMMAND_MESSAGE));
    }
}
