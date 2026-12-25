package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothBroadcasts;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class KothStopCommand extends KothSubCommand {

    private final KothApi api;
    private final KothMessages messages;
    private final KothBroadcasts broadcasts;

    KothStopCommand(KothApi api, KothMessages messages, KothBroadcasts broadcasts) {
        super("stop", Collections.emptyList(), "lazarus.koth.stop", false, false);
        this.api = api;
        this.messages = messages;
        this.broadcasts = broadcasts;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_STOP_USAGE));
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

        this.api.stopKoth(runningKoth);

        this.broadcasts.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_STOP_STOPPED)
            .replace("<player>", sender.getName()).replace("<koth>", koth.getName()));
    }
}
