package me.qiooip.lazarus.modules.conquest.bukkit.command;

import me.qiooip.lazarus.modules.conquest.api.ConquestBroadcasts;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelection;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelectionArea;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class ConquestAreaCommand extends ConquestSubCommand {

    private final ConquestMessages messages;
    private final ConquestBroadcasts broadcasts;
    private final ConquestSelection selection;

    ConquestAreaCommand(ConquestMessages messages, ConquestBroadcasts broadcasts, ConquestSelection selection) {
        super("area", Collections.emptyList(), "lazarus.conquest.area", true);
        this.messages = messages;
        this.broadcasts = broadcasts;
        this.selection = selection;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(!this.selection.hasSelection(player, ConquestSelectionArea.AREA)) {
            this.selection.toggleSelection(player, ConquestSelectionArea.AREA);
            player.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_AREA_MAKE_A_SELECTION));
            return;
        }

        if(!this.selection.hasBothPositions(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_AREA_SET_BOTH_POSITIONS));
            return;
        }

        if(this.selection.overlapsClaims(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_AREA_CLAIM_OVERLAPPING));
            return;
        }

        if(!this.selection.addConquestClaim(player)) return;
        this.selection.removeSelectionProcess(player);

        this.broadcasts.sendStaffMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_AREA_CREATED)
            .replace("<player>", player.getName()));
    }
}
