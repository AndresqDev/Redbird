package me.qiooip.lazarus.modules.kits.bukkit.command;

import me.qiooip.lazarus.modules.kits.api.KitMessages;
import org.bukkit.command.CommandSender;

final class KitListCommand extends KitSubCommand {

    private final KitCommandTarget target;

    KitListCommand(KitCommandTarget target, KitMessages messages) {
        super(messages, "list", "lazarus.kits.list", false);
        this.target = target;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        this.target.listKits(sender);
    }
}
