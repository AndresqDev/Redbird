package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothBroadcasts;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class KothStopAllCommand extends KothSubCommand {

    private final KothApi api;
    private final KothMessages messages;
    private final KothBroadcasts broadcasts;

    KothStopAllCommand(KothApi api, KothMessages messages, KothBroadcasts broadcasts) {
        super("stopall", Collections.emptyList(), "lazarus.koth.stopall", false, false);
        this.api = api;
        this.messages = messages;
        this.broadcasts = broadcasts;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(this.api.getRunningKoths().isEmpty()) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_STOP_ALL_NO_RUNNING_KOTHS));
            return;
        }

        this.api.stopAllKoths();

        this.broadcasts.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_STOP_ALL_STOPPED_ALL)
            .replace("<player>", sender.getName()));
    }
}
