package me.qiooip.lazarus.modules.conquest.bukkit.command;

import me.qiooip.lazarus.games.conquest.ZoneType;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelection;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelectionArea;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class ConquestSetCapzoneCommand extends ConquestSubCommand {

    private final ConquestApi api;
    private final ConquestMessages messages;
    private final ConquestSelection selection;

    ConquestSetCapzoneCommand(ConquestApi api, ConquestMessages messages, ConquestSelection selection) {
        super("setcapzone", Collections.emptyList(), "lazarus.conquest.setcapzone", true);
        this.api = api;
        this.messages = messages;
        this.selection = selection;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_SET_CAPZONE_USAGE));
            return;
        }

        ZoneType type;

        try {
            type = ZoneType.valueOf(args[0].toUpperCase());
        } catch(IllegalArgumentException error) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_EXCEPTION_INVALID_ZONE));
            return;
        }

        Player player = (Player) sender;

        if(!this.selection.hasSelection(player, ConquestSelectionArea.CAPZONE)) {
            this.selection.toggleSelection(player, ConquestSelectionArea.CAPZONE);
            player.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_SET_CAPZONE_MAKE_A_SELECTION));
            return;
        }

        if(!this.selection.hasBothPositions(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_SET_CAPZONE_SET_BOTH_POSITIONS));
            return;
        }

        this.api.getConquest().setCuboid(type, this.selection.selectionCuboid(player));
        this.selection.removeSelectionProcess(player);

        player.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_SET_CAPZONE_CREATED)
            .replace("<zone>", type.getName()));
    }
}
