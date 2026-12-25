package me.qiooip.lazarus.modules.dtc.bukkit.command;

import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcBroadcasts;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class DtcStopCommand extends DtcSubCommand {

    private final DtcBroadcasts broadcasts;

    DtcStopCommand(DtcApi api, DtcMessages messages, DtcBroadcasts broadcasts) {
        super(api, messages, "stop", Collections.emptyList(), "lazarus.dtc.stop", false);
        this.broadcasts = broadcasts;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(!this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.EXCEPTION_NOT_RUNNING));
            return;
        }

        this.api.stopDtc(null);
        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.STOP_STOPPED)
            .replace("<player>", sender.getName()));
    }
}
