package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothBroadcasts;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import me.qiooip.lazarus.modules.koth.api.KothSelection;
import me.qiooip.lazarus.modules.koth.api.KothSelectionArea;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class KothAreaCommand extends KothSubCommand {

    private final KothApi api;
    private final KothMessages messages;
    private final KothBroadcasts broadcasts;
    private final KothSelection selection;

    KothAreaCommand(KothApi api, KothMessages messages, KothBroadcasts broadcasts, KothSelection selection) {
        super("area", Collections.emptyList(), "lazarus.koth.area", true, false);
        this.api = api;
        this.messages = messages;
        this.broadcasts = broadcasts;
        this.selection = selection;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_AREA_USAGE));
            return;
        }

        KothData koth = this.api.getKoth(args[0]);

        if(koth == null) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_EXCEPTION_DOESNT_EXIST)
                .replace("<koth>", args[0]));
            return;
        }

        Player player = (Player) sender;

        if(!this.selection.hasSelection(player, KothSelectionArea.AREA)) {
            this.selection.toggleSelection(player, KothSelectionArea.AREA);
            player.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_AREA_MAKE_A_SELECTION));
            return;
        }

        if(!this.selection.hasBothPositions(player)) {
            player.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_AREA_SET_BOTH_POSITIONS));
            return;
        }

        if(this.selection.overlapsClaims(player)) {
            player.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_AREA_CLAIM_OVERLAPPING));
            return;
        }

        if(!this.selection.addClaim(player, koth)) return;
        this.selection.removeSelectionProcess(player);

        this.broadcasts.sendStaffMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_AREA_CREATED)
            .replace("<player>", player.getName()).replace("<koth>", koth.getName()));
    }
}
