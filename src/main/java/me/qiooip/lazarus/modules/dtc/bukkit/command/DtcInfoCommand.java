package me.qiooip.lazarus.modules.dtc.bukkit.command;

import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcLocationFormatter;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import me.qiooip.lazarus.modules.dtc.api.DtcSettings;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class DtcInfoCommand extends DtcSubCommand {

    private final DtcSettings settings;
    private final DtcLocationFormatter locationFormatter;

    DtcInfoCommand(DtcApi api, DtcMessages messages, DtcSettings settings, DtcLocationFormatter locationFormatter) {
        super(api, messages, "info", Collections.emptyList(), null, false);
        this.settings = settings;
        this.locationFormatter = locationFormatter;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        DtcData dtcData = this.api.getDtcData();

        if(dtcData.getLocation() == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.INFO_NOT_SETUP));
            return;
        }

        String location = this.locationFormatter.formatLocation(dtcData.getLocation());
        String amount = String.valueOf(this.settings.coreBreaks());

        this.messages.infoMessage().forEach(line -> sender.sendMessage(line
            .replace("<location>", location)
            .replace("<amount>", amount)));
    }
}
