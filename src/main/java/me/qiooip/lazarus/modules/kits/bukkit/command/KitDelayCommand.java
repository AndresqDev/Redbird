package me.qiooip.lazarus.modules.kits.bukkit.command;

import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.bukkit.KitData;
import me.qiooip.lazarus.modules.kits.domain.KitDurationParser;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.command.CommandSender;

final class KitDelayCommand extends KitSubCommand {

    private final KitCommandTarget target;

    KitDelayCommand(KitCommandTarget target, KitMessages messages) {
        super(messages, "delay", "lazarus.kits.delay", false);
        this.target = target;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.SET_DELAY_USAGE));
            return;
        }

        KitData kit = this.target.getKit(args[0]);

        if (kit == null) {
            sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.DOESNT_EXISTS)
                .replace("<kit>", args[0]));
            return;
        }

        Integer delay = KitDurationParser.tryParseInteger(args[1]);

        if (delay == null || delay != -1) {
            delay = KitDurationParser.parseSeconds(args[1]);

            if (delay == -1) {
                sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.COMMANDS_INVALID_DURATION));
                return;
            }
        }

        kit.setDelay(delay);

        sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.SET_DELAY_CHANGED)
            .replace("<kit>", args[0])
            .replace("<delay>", DurationFormatUtils.formatDurationWords(delay * 1000L, true, true)));
    }
}
