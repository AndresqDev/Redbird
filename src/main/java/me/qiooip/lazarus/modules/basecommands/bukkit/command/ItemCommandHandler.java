package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class ItemCommandHandler extends BaseCommandHandler {

    public ItemCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.item", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.message(BaseCommandMessage.ITEM_USAGE));
            return;
        }

        Player player = (Player) sender;
        ItemStack item = this.context().items().parseItem(args[0]);

        if(item == null) {
            sender.sendMessage(this.message(BaseCommandMessage.ITEM_INVALID_ITEM,
                "<item>", args[0]));
            return;
        }

        int amount = 64;

        if(args.length > 1) {
            if(!this.checkNumber(sender, args[1])) return;
            amount = Integer.parseInt(args[1]);
        }

        if(player.getInventory().firstEmpty() == -1) {
            sender.sendMessage(this.message(BaseCommandMessage.ITEM_INVENTORY_FULL));
            return;
        }

        item.setAmount(amount);
        player.getInventory().addItem(item);
        this.context().items().updateInventory(player);
        player.sendMessage(this.message(BaseCommandMessage.ITEM_RECEIVED,
            "<item>", this.context().items().itemName(item),
            "<amount>", String.valueOf(amount)));
    }
}
