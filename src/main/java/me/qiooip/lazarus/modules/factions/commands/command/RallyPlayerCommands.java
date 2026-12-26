package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.event.FactionRallyEvent;
import me.qiooip.lazarus.factions.event.FactionRallyEvent.RallyEventType;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

public final class RallyPlayerCommands {

    private RallyPlayerCommands() {
    }

    public static final class RallyCommand extends FactionSubCommand {

        public RallyCommand(FactionsCommandContext context) {
            super(context, "rally", Collections.singletonList("setrally"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            Location playerLocation = player.getLocation();

            faction.setRallyLocation(playerLocation);

            String location = this.settings().factionRallyIncludeYCoordinate()
                ? this.formatting().locationNameWithWorld(playerLocation)
                : this.formatting().locationNameWithWorldWithoutY(playerLocation);

            faction.sendMessage(this.prefix() + this.messages().factionsRallySet()
                .replace("<player>", player.getName())
                .replace("<location>", location));

            new FactionRallyEvent(player.getUniqueId(), playerLocation, faction, RallyEventType.ADD);
        }
    }

    public static final class RemoveRallyCommand extends FactionSubCommand {

        public RemoveRallyCommand(FactionsCommandContext context) {
            super(context, "removerally", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(faction.getRallyLocation() == null) {
                player.sendMessage(this.prefix() + this.messages().factionsRemoveRallyNotSet());
                return;
            }

            faction.setRallyLocation(null);

            faction.sendMessage(this.prefix() + this.messages().factionsRemoveRallyRemoved()
                .replace("<player>", player.getName()));

            new FactionRallyEvent(player.getUniqueId(), null, faction, RallyEventType.REMOVE);
        }
    }
}
