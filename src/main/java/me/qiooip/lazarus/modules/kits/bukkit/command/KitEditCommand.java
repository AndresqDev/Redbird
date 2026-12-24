package me.qiooip.lazarus.modules.kits.bukkit.command;

import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.bukkit.KitData;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

final class KitEditCommand extends KitSubCommand {

    private final KitCommandTarget target;

    KitEditCommand(KitCommandTarget target, KitMessages messages) {
        super(messages, "edit", "lazarus.kits.edit", true);
        this.target = target;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.EDIT_USAGE));
            return;
        }

        KitData kit = this.target.getKit(args[0]);

        if (kit == null) {
            sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.DOESNT_EXISTS)
                .replace("<kit>", args[0]));
            return;
        }

        this.target.editKit(player, kit);
    }
}
