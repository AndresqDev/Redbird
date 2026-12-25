package me.qiooip.lazarus.modules.dtc.bukkit.command;

import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import me.qiooip.lazarus.modules.dtc.api.DtcSettings;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class DtcStartCommand extends DtcSubCommand {

    private final DtcSettings settings;

    DtcStartCommand(DtcApi api, DtcMessages messages, DtcSettings settings) {
        super(api, messages, "start", Collections.emptyList(), "lazarus.dtc.start", false);
        this.settings = settings;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.EXCEPTION_ALREADY_RUNNING));
            return;
        }

        if(args.length == 0) {
            this.api.startDtc(sender, this.settings.coreBreaks());
            return;
        }

        if(!this.checkNumber(sender, args[0])) return;

        this.api.startDtc(sender, Integer.parseInt(args[0]));
    }
}
