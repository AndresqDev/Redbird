package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothFormatter;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class KothStartCommand extends KothSubCommand {

    private final KothApi api;
    private final KothMessages messages;
    private final KothFormatter formatter;

    KothStartCommand(KothApi api, KothMessages messages, KothFormatter formatter) {
        super("start", Collections.emptyList(), "lazarus.koth.start", false, false);
        this.api = api;
        this.messages = messages;
        this.formatter = formatter;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_START_USAGE));
            return;
        }

        if(this.api.isMaxRunningKothsReached()) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_EXCEPTION_MAX_RUNNING_KOTHS_AMOUNT_REACHED));
            return;
        }

        KothData koth = this.api.getKoth(args[0]);

        if(koth == null) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_EXCEPTION_DOESNT_EXIST)
                .replace("<koth>", args[0]));
            return;
        }

        RunningKoth runningKoth = this.api.getRunningKoth(args[0]);

        if(runningKoth != null) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_START_ALREADY_RUNNING)
                .replace("<koth>", koth.getName()));
            return;
        }

        int time = args.length == 1 ? koth.getCaptime() : this.formatter.parseSeconds(args[1]);

        if(time == -1) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(KothMessage.COMMANDS_INVALID_DURATION));
            return;
        }

        this.api.startKoth(koth, time);
    }
}
