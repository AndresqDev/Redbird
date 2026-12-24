package me.qiooip.lazarus.modules.kits.bukkit.command;

import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.bukkit.KitData;
import me.qiooip.lazarus.modules.kits.domain.KitDurationParser;
import me.qiooip.lazarus.modules.kits.domain.KitType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

final class KitCreateCommand extends KitSubCommand {

    private final KitCommandTarget target;

    KitCreateCommand(KitCommandTarget target, KitMessages messages) {
        super(messages, "create", "lazarus.kits.create", true);
        this.target = target;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if (args.length < 3) {
            player.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.CREATE_USAGE));
            return;
        }

        KitData kit = this.target.getKit(args[1]);

        if (kit != null) {
            player.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.ALREADY_EXISTS)
                .replace("<kit>", kit.getName()));
            return;
        }

        KitType kitType = KitType.fromName(args[1].toUpperCase());

        if (kitType == null || kitType == KitType.SPECIAL) {
            player.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.CREATE_INVALID_KIT_TYPE)
                .replace("<type>", args[1]));
            return;
        }

        Integer delay = KitDurationParser.tryParseInteger(args[2]);

        if (delay == null || delay != -1) {
            delay = KitDurationParser.parseSeconds(args[2]);

            if (delay == -1) {
                sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.COMMANDS_INVALID_DURATION));
                return;
            }
        }

        this.target.createKit(args[0], kitType, delay);
        player.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.CREATE_CREATED)
            .replace("<kit>", args[0]));
    }
}
