package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class RenameCommandHandler extends BaseCommandHandler {

    public RenameCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.rename", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(args.length == 0) {
            player.sendMessage(this.message(BaseCommandMessage.RENAME_USAGE));
            return;
        }

        ItemStack item = player.getItemInHand();

        if(item == null || item.getType() == Material.AIR) {
            player.sendMessage(this.message(BaseCommandMessage.ITEMS_NOT_HOLDING));
            return;
        }

        String newName = this.context().text().translate(
            this.context().text().joinArray(args, " ", 1));

        if(newName.length() > this.context().settings().renameMaxLength()) {
            player.sendMessage(this.message(BaseCommandMessage.RENAME_MAX_LENGTH_EXCEEDED,
                "<length>", String.valueOf(this.context().settings().renameMaxLength())));
            return;
        }

        boolean newNameValid = true;

        for(int i = 1; i < args.length; i++) {
            if(this.context().settings().renameBlacklistedWords().contains(args[i].toLowerCase())) {
                newNameValid = false;
                break;
            }
        }

        if(!newNameValid) {
            player.sendMessage(this.message(BaseCommandMessage.RENAME_BLACKLISTED_WORD));
            return;
        }

        this.context().items().applyDisplayName(item, newName);
        player.sendMessage(this.message(BaseCommandMessage.RENAME_RENAMED,
            "<name>", newName));
    }
}
