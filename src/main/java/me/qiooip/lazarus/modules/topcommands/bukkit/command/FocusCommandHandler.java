package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsRole;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsServer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class FocusCommandHandler extends TopCommandHandler {

    private final TopCommandsFactions factions;
    private final TopCommandsServer server;

    public FocusCommandHandler(
        TopCommandsMessages messages,
        TopCommandsScheduler scheduler,
        TopCommandsFactions factions,
        TopCommandsServer server
    ) {
        super(messages, scheduler, null, true, false);
        this.factions = Objects.requireNonNull(factions, "factions");
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.factionPrefix() + this.messages.focusUsage());
            return;
        }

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

        Player target = this.server.player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        if(faction.isMember(target)) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.focusCannotFocus());
            return;
        }

        if(faction.focusedPlayer() == target.getUniqueId()) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.focusAlreadyFocusing()
                .replace("<player>", target.getName()));
            return;
        }

        faction.focusPlayer(target);
        for(String line : this.messages.focusFocused()) {
            faction.sendMessage(line.replace("<target>", target.getName()));
        }
    }
}
