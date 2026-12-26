package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class RelationCommands {

    private RelationCommands() {
    }

    public static final class AllyCommand extends FactionSubCommand {

        public AllyCommand(FactionsCommandContext context) {
            super(context, "ally", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(this.settings().factionMaxAllies() <= 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsAlliesDisabled());
                return;
            }

            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsAllyUsage());
                return;
            }

            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(!faction.getMember(player).getRole().isAtLeast(Role.CAPTAIN)) {
                player.sendMessage(this.prefix() + this.messages().factionsNoPermission()
                    .replace("<role>", Role.CAPTAIN.getName()));
                return;
            }

            PlayerFaction targetFaction = this.api().searchForFaction(args[0]);

            if(targetFaction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(faction == targetFaction) {
                player.sendMessage(this.prefix() + this.messages().factionsAllyCannotAllySelf());
                return;
            }

            if(faction.getAllies().size() >= this.settings().factionMaxAllies()) {
                player.sendMessage(this.prefix() + this.messages().factionsAllyMaxAlliesSelf());
                return;
            }

            if(targetFaction.getAllies().size() >= this.settings().factionMaxAllies()) {
                player.sendMessage(this.prefix() + this.messages().factionsAllyMaxAlliesOthers()
                    .replace("<faction>", targetFaction.getName()));
                return;
            }

            if(faction.isAlly(targetFaction)) {
                player.sendMessage(this.prefix() + this.messages().factionsAllyAlreadyAllies()
                    .replace("<faction>", targetFaction.getName()));
                return;
            }

            if(targetFaction.getAllyInvitations().contains(faction.getId())) {
                if(!this.api().acceptAllyRequest(faction, targetFaction)) return;

                faction.sendMessage(this.prefix() + this.messages().factionsAllyAccepted()
                    .replace("<faction>", targetFaction.getName()));
                targetFaction.sendMessage(this.prefix() + this.messages().factionsAllyAccepted()
                    .replace("<faction>", faction.getName()));
                return;
            }

            if(faction.getAllyInvitations().contains(targetFaction.getId())) {
                player.sendMessage(this.prefix() + this.messages().factionsAllyRequestAlreadySent()
                    .replace("<faction>", targetFaction.getName()));
                return;
            }

            faction.getAllyInvitations().add(targetFaction.getId());

            faction.sendMessage(this.prefix() + this.messages().factionsAllyRequestedSelf()
                .replace("<faction>", targetFaction.getName()));
            targetFaction.sendMessage(this.prefix() + this.messages().factionsAllyRequestedOthers()
                .replace("<faction>", faction.getName()));
        }
    }

    public static final class UnallyCommand extends FactionSubCommand {

        public UnallyCommand(FactionsCommandContext context) {
            super(context, "unally", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(this.settings().factionMaxAllies() <= 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsAlliesDisabled());
                return;
            }

            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsUnallyUsage());
                return;
            }

            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(!faction.getMember(player).getRole().isAtLeast(Role.CAPTAIN)) {
                player.sendMessage(this.prefix() + this.messages().factionsNoPermission()
                    .replace("<role>", Role.CAPTAIN.getName()));
                return;
            }

            PlayerFaction targetFaction = this.api().searchForFaction(args[0]);

            if(targetFaction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!faction.isAlly(targetFaction)) {
                sender.sendMessage(this.prefix() + this.messages().factionsUnallyNotAllies()
                    .replace("<faction>", targetFaction.getName(sender)));
                return;
            }

            if(!this.api().removeAllyRelation(faction, targetFaction)) return;

            faction.sendMessage(this.prefix() + this.messages().factionsUnallyRemoved()
                .replace("<faction>", targetFaction.getName()));
            targetFaction.sendMessage(this.prefix() + this.messages().factionsUnallyRemoved()
                .replace("<faction>", faction.getName()));
        }
    }
}
