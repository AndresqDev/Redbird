package me.qiooip.lazarus.modules.dtc.bukkit.command;

import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class DtcTeleportCommand extends DtcSubCommand {

    DtcTeleportCommand(DtcApi api, DtcMessages messages) {
        super(api, messages, "teleport", Collections.singletonList("tp"), "lazarus.dtc.teleport", true);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        DtcData dtcData = this.api.getDtcData();

        if(dtcData.getLocation() == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.TELEPORT_CORE_NOT_SET));
            return;
        }

        Player player = (Player) sender;
        player.teleport(dtcData.getLocation().clone().add(0.5, 2, 0.5));
    }
}
