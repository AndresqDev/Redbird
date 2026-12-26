package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsRole;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsServer;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class UnfocusCommandHandler extends TopCommandHandler {

    private final TopCommandsFactions factions;
    private final TopCommandsServer server;

    public UnfocusCommandHandler(
        TopCommandsMessages messages,
        TopCommandsScheduler scheduler,
        TopCommandsFactions factions,
        TopCommandsServer server
    ) {
        super(messages, scheduler, null, true, true);
        this.factions = Objects.requireNonNull(factions, "factions");
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        TopCommandsFactions.TopCommandsFaction faction = this.factions.playerFaction(player);

        if(faction == null) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.factionsNotInFactionSelf());
            return;
        }

        if(!faction.hasRoleAtLeast(player, TopCommandsRole.CAPTAIN)) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.factionsNoPermission()
                .replace("<role>", this.factions.roleName(TopCommandsRole.CAPTAIN)));
            return;
        }

        if(faction.focusedPlayer() == null) {
            sender.sendMessage(this.messages.factionPrefix() + this.messages.unfocusNotFocusing());
            return;
        }

        OfflinePlayer target = this.server.offlinePlayer(faction.focusedPlayer());

        faction.unfocusPlayer(target);
        player.sendMessage(this.messages.factionPrefix() + this.messages.unfocusUnfocused()
            .replace("<player>", target.getName()));
    }
}
