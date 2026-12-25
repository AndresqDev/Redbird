package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothBroadcasts;
import me.qiooip.lazarus.modules.koth.api.KothFormatter;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class KothSetTimeCommand extends KothSubCommand {

    private final KothApi api;
    private final KothMessages messages;
    private final KothBroadcasts broadcasts;
    private final KothFormatter formatter;

    KothSetTimeCommand(KothApi api, KothMessages messages, KothBroadcasts broadcasts, KothFormatter formatter) {
        super("settime", Collections.emptyList(), "lazarus.koth.settime", false, false);
        this.api = api;
        this.messages = messages;
        this.broadcasts = broadcasts;
        this.formatter = formatter;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length < 2) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_SET_TIME_USAGE));
            return;
        }

        KothData koth = this.api.getKoth(args[0]);

        if(koth == null) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_EXCEPTION_DOESNT_EXIST)
                .replace("<koth>", args[0]));
            return;
        }

        RunningKoth runningKoth = this.api.getRunningKoth(args[0]);

        if(runningKoth == null) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_EXCEPTION_NOT_RUNNING)
                .replace("<koth>", koth.getName()));
            return;
        }

        int duration = this.formatter.parseSeconds(args[1]);

        if(duration == -1) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(KothMessage.COMMANDS_INVALID_DURATION));
            return;
        }

        runningKoth.changeCapTime(duration);

        this.broadcasts.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_SET_TIME_CHANGED)
            .replace("<koth>", koth.getName())
            .replace("<time>", this.formatter.formatDuration(duration)));
    }
}
