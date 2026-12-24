package me.qiooip.lazarus.modules.kits.bukkit.command;

import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.bukkit.KitData;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

final class KitGiveCommand extends KitSubCommand {

    private final KitCommandTarget target;

    KitGiveCommand(KitCommandTarget target, KitMessages messages) {
        super(messages, "give", "lazarus.kits.give", false);
        this.target = target;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.GIVE_USAGE));
            return;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (!this.checkPlayer(sender, target, args[0])) return;

        KitData kit = this.target.getKit(args[1]);

        if (kit == null) {
            sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.DOESNT_EXISTS)
                .replace("<kit>", args[1]));
            return;
        }

        this.target.giveKitWithCommand(sender, target, kit);
    }
}
