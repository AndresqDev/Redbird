package me.qiooip.lazarus.modules.kits.bukkit.command;

import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.bukkit.KitData;
import me.qiooip.lazarus.modules.kits.domain.KitType;
import org.bukkit.command.CommandSender;

final class KitRemoveCommand extends KitSubCommand {

    private final KitCommandTarget target;

    KitRemoveCommand(KitCommandTarget target, KitMessages messages) {
        super(messages, "remove", "lazarus.kits.remove", false);
        this.target = target;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.REMOVE_USAGE));
            return;
        }

        KitData kit = this.target.getKit(args[0]);

        if (kit == null) {
            sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.DOESNT_EXISTS)
                .replace("<kit>", args[0]));
            return;
        }

        if (kit.getType() == KitType.SPECIAL) {
            sender.sendMessage(this.messages.kitPrefix()
                + this.messages.message(KitMessage.REMOVE_CANNOT_REMOVE_SPECIAL_EVENT_KIT));
            return;
        }

        this.target.removeKit(kit);
        sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.REMOVE_REMOVED)
            .replace("<kit>", kit.getName()));
    }
}
