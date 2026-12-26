package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.stream.Stream;

public final class RepairCommandHandler extends BaseCommandHandler {

    public RepairCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.repair", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(args.length < 1) {
            player.sendMessage(this.message(BaseCommandMessage.REPAIR_USAGE));
            return;
        }

        switch(args[0].toLowerCase()) {
            case "hand": {
                ItemStack item = player.getItemInHand();

                if(item == null || item.getType() == Material.AIR) {
                    player.sendMessage(this.message(BaseCommandMessage.ITEMS_NOT_HOLDING));
                    return;
                }

                if(!this.context().items().isRepairable(item.getType())) {
                    player.sendMessage(this.message(BaseCommandMessage.REPAIR_NOT_REPAIRABLE));
                    return;
                }

                item.setDurability((short) 0);
                player.sendMessage(this.message(BaseCommandMessage.REPAIR_REPAIRED_ITEM,
                    "<item>", this.context().items().itemName(item)));
                return;
            }
            case "all": {
                Stream.of(player.getInventory().getContents())
                    .filter(item -> item != null && item.getType() != Material.AIR
                        && this.context().items().isRepairable(item.getType()))
                    .forEach(item -> item.setDurability((short) 0));

                Stream.of(player.getInventory().getArmorContents())
                    .filter(item -> item != null && item.getType() != Material.AIR)
                    .forEach(item -> item.setDurability((short) 0));

                player.sendMessage(this.message(BaseCommandMessage.REPAIR_REPAIRED_ALL));
                return;
            }
            default:
                player.sendMessage(this.message(BaseCommandMessage.REPAIR_USAGE));
        }
    }
}
