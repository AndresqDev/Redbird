package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class GiveCommandHandler extends BaseCommandHandler {

    public GiveCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.give", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length < 2) {
            sender.sendMessage(this.message(BaseCommandMessage.GIVE_USAGE));
            return;
        }

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        ItemStack item = this.context().items().parseItem(args[1]);

        if(item == null) {
            sender.sendMessage(this.message(BaseCommandMessage.GIVE_INVALID_ITEM,
                "<item>", args[1]));
            return;
        }

        int amount = 64;

        if(args.length > 2) {
            if(!this.checkNumber(sender, args[2])) return;
            amount = Integer.parseInt(args[2]);
        }

        boolean drop = false;

        if(target.getInventory().firstEmpty() == -1) {
            if(this.context().settings().kitmapModeEnabled()
                && this.context().settings().kitmapKillstreakEnabled()) {
                drop = !this.context().items().removeSplashFromInventory(
                    target.getInventory());
            } else {
                sender.sendMessage(this.message(BaseCommandMessage.GIVE_INVENTORY_FULL,
                    "<player>", target.getName()));
                return;
            }
        }

        item.setAmount(amount);

        if(drop) {
            target.getWorld().dropItemNaturally(target.getLocation(), item);
        } else {
            target.getInventory().addItem(item);
            this.context().items().updateInventory(target);
        }

        sender.sendMessage(this.message(BaseCommandMessage.GIVE_GIVEN_SENDER,
            "<player>", target.getName(),
            "<item>", this.context().items().itemName(item),
            "<amount>", String.valueOf(amount)));
        target.sendMessage(this.message(BaseCommandMessage.GIVE_GIVEN_OTHERS,
            "<player>", sender.getName(),
            "<item>", this.context().items().itemName(item),
            "<amount>", String.valueOf(amount)));
    }
}
