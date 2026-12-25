package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothBroadcasts;
import me.qiooip.lazarus.modules.koth.api.KothFormatter;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import org.bukkit.command.CommandSender;

import java.util.Arrays;

final class KothFactionPointsCommand extends KothSubCommand {

    private final KothApi api;
    private final KothMessages messages;
    private final KothBroadcasts broadcasts;
    private final KothFormatter formatter;
    private final String prefix;

    KothFactionPointsCommand(KothApi api, KothMessages messages, KothBroadcasts broadcasts,
                             KothFormatter formatter, String prefix) {
        super("factionpoints", Arrays.asList("setfactionpoints", "setpoints"),
            "lazarus.koth.factionpoints", false, false);
        this.api = api;
        this.messages = messages;
        this.broadcasts = broadcasts;
        this.formatter = formatter;
        this.prefix = prefix;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length < 2) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_FACTION_POINTS_USAGE));
            return;
        }

        KothData koth = this.api.getKoth(args[0]);

        if(koth == null) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_EXCEPTION_DOESNT_EXIST)
                .replace("<koth>", args[0]));
            return;
        }

        if(!this.formatter.isInteger(args[1])) {
            sender.sendMessage(this.prefix + this.messages.message(KothMessage.COMMANDS_INVALID_NUMBER));
            return;
        }

        int factionPoints = Math.abs(Integer.parseInt(args[1]));
        koth.setFactionPoints(factionPoints);

        this.broadcasts.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_FACTION_POINTS_CHANGED)
            .replace("<koth>", koth.getName())
            .replace("<points>", String.valueOf(factionPoints)));
    }
}
