package me.qiooip.lazarus.modules.conquest.bukkit.command;

import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactionRef;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactions;
import me.qiooip.lazarus.modules.conquest.api.ConquestFormatter;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;
import me.qiooip.lazarus.modules.conquest.api.ConquestSettings;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class ConquestSetPointsCommand extends ConquestSubCommand {

    private final ConquestApi api;
    private final ConquestMessages messages;
    private final ConquestFactions factions;
    private final ConquestFormatter formatter;
    private final ConquestSettings settings;
    private final String prefix;

    ConquestSetPointsCommand(ConquestApi api, ConquestMessages messages, ConquestFactions factions,
                             ConquestFormatter formatter, ConquestSettings settings, String prefix) {
        super("setpoints", Collections.emptyList(), "lazarus.conquest.setpoints", false);
        this.api = api;
        this.messages = messages;
        this.factions = factions;
        this.formatter = formatter;
        this.settings = settings;
        this.prefix = prefix;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length < 2) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_SET_POINTS_USAGE));
            return;
        }

        RunningConquest runningConquest = this.api.getRunningConquest();

        if(runningConquest == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_EXCEPTION_NOT_RUNNING));
            return;
        }

        ConquestFactionRef faction = this.factions.searchPlayerFaction(args[0]);

        if(faction == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_SET_POINTS_INVALID_FACTION)
                .replace("<argument>", args[0]));
            return;
        }

        if(!this.formatter.isInteger(args[1])) {
            sender.sendMessage(this.prefix + this.messages.message(ConquestMessage.COMMANDS_INVALID_NUMBER));
            return;
        }

        int amount = Math.min(Integer.parseInt(args[1]), this.settings.pointsToWin() - 1);
        this.factions.setFactionPoints(runningConquest, faction.getId(), amount);

        sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_SET_POINTS_CHANGED)
            .replace("<faction>", faction.getName())
            .replace("<amount>", String.valueOf(amount)));
    }
}
