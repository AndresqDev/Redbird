package me.qiooip.lazarus.modules.dtc.bukkit.command;

import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcBroadcasts;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import me.qiooip.lazarus.modules.dtc.api.DtcSelection;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class DtcAreaCommand extends DtcSubCommand {

    private final DtcSelection selection;
    private final DtcBroadcasts broadcasts;

    DtcAreaCommand(DtcApi api, DtcMessages messages, DtcSelection selection, DtcBroadcasts broadcasts) {
        super(api, messages, "area", Collections.emptyList(), "lazarus.dtc.area", true);
        this.selection = selection;
        this.broadcasts = broadcasts;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        DtcSelection.AreaOutcome outcome = this.selection.createArea(player);

        switch(outcome) {
            case SELECTION_STARTED:
                player.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.AREA_MAKE_A_SELECTION));
                return;
            case POSITIONS_MISSING:
                player.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.AREA_SET_BOTH_POSITIONS));
                return;
            case OVERLAPPING:
                player.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.AREA_CLAIM_OVERLAPPING));
                return;
            case CREATED:
                this.broadcasts.sendStaffMessage(this.messages.prefix() + this.messages.message(DtcMessage.AREA_CREATED)
                    .replace("<player>", player.getName()));
                return;
            default:
                return;
        }
    }
}
