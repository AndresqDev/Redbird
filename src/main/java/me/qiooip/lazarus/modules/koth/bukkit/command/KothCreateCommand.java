package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothFormatter;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import me.qiooip.lazarus.modules.koth.api.KothSelection;
import me.qiooip.lazarus.modules.koth.api.KothSelectionArea;
import me.qiooip.lazarus.modules.koth.api.KothSettings;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class KothCreateCommand extends KothSubCommand {

    private final KothApi api;
    private final KothMessages messages;
    private final KothSettings settings;
    private final KothFormatter formatter;
    private final KothSelection selection;

    KothCreateCommand(KothApi api, KothMessages messages, KothSettings settings,
                      KothFormatter formatter, KothSelection selection) {
        super("create", Collections.singletonList("new"), "lazarus.koth.create", true, false);
        this.api = api;
        this.messages = messages;
        this.settings = settings;
        this.formatter = formatter;
        this.selection = selection;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_CREATE_USAGE));
            return;
        }

        KothData koth = this.api.getKoth(args[0]);

        if(koth != null) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_CREATE_ALREADY_EXISTS)
                .replace("<koth>", koth.getName()));
            return;
        }

        Player player = (Player) sender;

        if(!this.selection.hasSelection(player, KothSelectionArea.CAPZONE)) {
            this.selection.toggleSelection(player, KothSelectionArea.CAPZONE);
            player.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_CREATE_MAKE_A_SELECTION));
            return;
        }

        if(!this.selection.hasBothPositions(player)) {
            player.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_CREATE_SET_BOTH_POSITIONS));
            return;
        }

        int captime = args.length == 1 ? this.settings.defaultCapTime() : this.formatter.parseSeconds(args[1]);

        if(captime == -1) {
            sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KothMessage.COMMANDS_INVALID_DURATION));
            return;
        }

        this.api.createKoth(sender, args[0], captime, this.selection.selectionCuboid(player));
        this.selection.removeSelectionProcess(player);

        player.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_CREATE_CREATED)
            .replace("<koth>", args[0]));
    }
}
