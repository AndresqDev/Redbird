package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsServer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class TellLocationCommandHandler extends TopCommandHandler {

    private final TopCommandsFactions factions;
    private final TopCommandsServer server;
    private final TopCommandsFormatter formatter;

    public TellLocationCommandHandler(
        TopCommandsMessages messages,
        TopCommandsScheduler scheduler,
        TopCommandsFactions factions,
        TopCommandsServer server,
        TopCommandsFormatter formatter
    ) {
        super(messages, scheduler, "lazarus.telllocation", true, false);
        this.factions = Objects.requireNonNull(factions, "factions");
        this.server = Objects.requireNonNull(server, "server");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        TopCommandsFactions.TopCommandsFaction faction = this.factions.playerFaction(player);

        if(faction == null) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.factionsNotInFactionSelf());
            return;
        }

        if(args.length > 0 && player.hasPermission("lazarus.telllocation.others")) {
            Player target = this.server.player(args[0]);
            if(!this.checkPlayer(sender, target, args[0])) return;

            if(!this.factions.sameFaction(player, target)) {
                player.sendMessage(this.messages.factionsNotInFactionOthers()
                    .replace("<player>", target.getName()));
                return;
            }

            player.sendMessage(this.messages.tellLocationMessage()
                .replace("<player>", target.getName())
                .replace("<world>", this.formatter.worldName(target.getLocation()))
                .replace("<location>", this.formatter.locationName(target.getLocation())));
            return;
        }

        faction.sendMessage(this.messages.tellLocationMessage()
            .replace("<player>", player.getName())
            .replace("<world>", this.formatter.worldName(player.getLocation()))
            .replace("<location>", this.formatter.locationName(player.getLocation())));
    }
}
