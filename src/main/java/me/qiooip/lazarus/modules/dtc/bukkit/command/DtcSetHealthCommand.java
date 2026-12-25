package me.qiooip.lazarus.modules.dtc.bukkit.command;

import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcBroadcasts;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class DtcSetHealthCommand extends DtcSubCommand {

    private final DtcBroadcasts broadcasts;

    DtcSetHealthCommand(DtcApi api, DtcMessages messages, DtcBroadcasts broadcasts) {
        super(api, messages, "sethealth", Collections.emptyList(), "lazarus.dtc.sethealth", false);
        this.broadcasts = broadcasts;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.SET_HEALTH_USAGE));
            return;
        }

        if(!this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.EXCEPTION_NOT_RUNNING));
            return;
        }

        if(!this.checkNumber(sender, args[0])) return;

        int newHealth = Math.max(1, Math.abs(Integer.parseInt(args[0])));
        this.api.getDtcData().setBreaksLeft(newHealth);

        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.SET_HEALTH_CHANGED)
            .replace("<health>", String.valueOf(newHealth)));
    }
}
