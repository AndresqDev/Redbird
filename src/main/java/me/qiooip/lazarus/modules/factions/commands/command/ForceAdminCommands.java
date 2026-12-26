package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class ForceAdminCommands {

    private ForceAdminCommands() {
    }

    public static final class ForceDemoteCommand extends FactionSubCommand {

        public ForceDemoteCommand(FactionsCommandContext context) {
            super(context, "forcedemote", java.util.Collections.emptyList(), "lazarus.factions.forcedemote",
                false, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsForceDemoteUsage());
                return;
            }

            OfflinePlayer target = this.server().offlinePlayer(args[0]);
            if(!this.checkOfflinePlayer(sender, target, args[0])) return;

            PlayerFaction faction = this.api().getPlayerFaction(target.getUniqueId());

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsNotInFaction()
                    .replace("<player>", target.getName()));
                return;
            }

            FactionPlayer targetPlayer = faction.getMember(target);

            if(targetPlayer.getRole() == Role.LEADER) {
                sender.sendMessage(this.prefix() + this.messages().factionsForceDemoteCannotDemoteLeader());
                return;
            }

            if(targetPlayer.getRole().getDemote() == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsForceDemoteMinDemote());
                return;
            }

            targetPlayer.setRole(targetPlayer.getRole().getDemote());

            if(this.settings().tabEnabled()) {
                this.tab().updateFactionPlayerList(faction);
            }

            sender.sendMessage(this.prefix() + this.messages().factionsForceDemotedSender()
                .replace("<player>", target.getName()).replace("<role>", targetPlayer.getRole().getName()));

            faction.sendMessage(this.prefix() + this.messages().factionsForceDemotedFaction()
                .replace("<player>", target.getName()).replace("<role>", targetPlayer.getRole().getName()));
        }
    }

    public static final class ForceJoinCommand extends FactionSubCommand {

        public ForceJoinCommand(FactionsCommandContext context) {
            super(context, "forcejoin", "lazarus.factions.forcejoin", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsForceJoinUsage());
                return;
            }

            Player player = (Player) sender;

            if(this.api().getPlayerFaction(player) != null) {
                player.sendMessage(this.prefix() + this.messages().factionsAlreadyInFactionSelf());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!this.api().joinFaction(player, faction)) return;

            faction.sendMessage(this.prefix() + this.messages().factionsForceJoined()
                .replace("<player>", player.getName()));
        }
    }

    public static final class ForceKickCommand extends FactionSubCommand {

        public ForceKickCommand(FactionsCommandContext context) {
            super(context, "forcekick", java.util.Collections.emptyList(), "lazarus.factions.forcekick",
                false, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsForceKickUsage());
                return;
            }

            OfflinePlayer target = this.server().offlinePlayer(args[0]);
            if(!this.checkOfflinePlayer(sender, target, args[0])) return;

            PlayerFaction faction = this.api().getPlayerFaction(target.getUniqueId());

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsNotInFaction()
                    .replace("<player>", target.getName()));
                return;
            }

            FactionPlayer targetPlayer = faction.getMember(target);

            if(targetPlayer.getRole() == Role.LEADER) {
                sender.sendMessage(this.prefix() + this.messages().factionsForceKickCannotKickLeader());
                return;
            }

            if(!this.api().kickPlayer(target, faction)) return;

            sender.sendMessage(this.prefix() + this.messages().factionsForceKickedSender()
                .replace("<player>", target.getName()).replace("<faction>", faction.getName()));

            if(target.isOnline()) {
                target.getPlayer().sendMessage(this.prefix()
                    + this.messages().factionsForceKickedSelf().replace("<name>", faction.getName()));
            }

            faction.sendMessage(this.prefix() + this.messages().factionsForceKickedOthers()
                .replace("<player>", target.getName()));
        }
    }

    public static final class ForceLeaderCommand extends FactionSubCommand {

        public ForceLeaderCommand(FactionsCommandContext context) {
            super(context, "forceleader", java.util.Collections.emptyList(), "lazarus.factions.forceleader",
                false, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsForceLeaderUsage());
                return;
            }

            OfflinePlayer target = this.server().offlinePlayer(args[0]);
            if(!this.checkOfflinePlayer(sender, target, args[0])) return;

            PlayerFaction faction = this.api().getPlayerFaction(target.getUniqueId());

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsNotInFaction()
                    .replace("<player>", target.getName()));
                return;
            }

            FactionPlayer targetPlayer = faction.getMember(target);

            if(targetPlayer.getRole() == Role.LEADER) {
                sender.sendMessage(this.prefix() + this.messages().factionsForceLeaderAlreadyLeader()
                    .replace("<player>", target.getName()));
                return;
            }

            faction.getLeader().setRole(Role.CO_LEADER);
            targetPlayer.setRole(Role.LEADER);

            if(this.settings().tabEnabled()) {
                this.tab().updateFactionPlayerList(faction);
            }

            sender.sendMessage(this.prefix() + this.messages().factionsForceLeaderChangedSender()
                .replace("<player>", target.getName()).replace("<faction>", faction.getName()));

            faction.sendMessage(this.prefix() + this.messages().factionsForceLeaderChangedFaction()
                .replace("<sender>", sender.getName()).replace("<player>", target.getName()));
        }
    }

    public static final class ForcePromoteCommand extends FactionSubCommand {

        public ForcePromoteCommand(FactionsCommandContext context) {
            super(context, "forcepromote", java.util.Collections.emptyList(), "lazarus.factions.forcepromote",
                false, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsForcePromoteUsage());
                return;
            }

            OfflinePlayer target = this.server().offlinePlayer(args[0]);
            if(!this.checkOfflinePlayer(sender, target, args[0])) return;

            PlayerFaction faction = this.api().getPlayerFaction(target.getUniqueId());

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsNotInFaction()
                    .replace("<player>", target.getName()));
                return;
            }

            FactionPlayer targetPlayer = faction.getMember(target);

            if(targetPlayer.getRole().getPromote() == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsForcePromoteMaxPromote());
                return;
            }

            targetPlayer.setRole(targetPlayer.getRole().getPromote());

            if(this.settings().tabEnabled()) {
                this.tab().updateFactionPlayerList(faction);
            }

            sender.sendMessage(this.prefix() + this.messages().factionsForcePromotedSender()
                .replace("<player>", target.getName()).replace("<role>", targetPlayer.getRole().getName()));

            faction.sendMessage(this.prefix() + this.messages().factionsForcePromotedFaction()
                .replace("<player>", target.getName()).replace("<role>", targetPlayer.getRole().getName()));
        }
    }

    public static final class ForceRenameCommand extends FactionSubCommand {

        public ForceRenameCommand(FactionsCommandContext context) {
            super(context, "forcerename", "lazarus.factions.forcerename");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsForceRenameUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(faction.getName().equalsIgnoreCase(args[1])) {
                sender.sendMessage(this.prefix() + this.messages().factionsForceRenameSameName()
                    .replace("<name>", args[1]));
                return;
            }

            if(this.settings().factionNameDisallowedNames().contains(args[1].toLowerCase())) {
                sender.sendMessage(this.prefix() + this.messages().factionsBlockedFactionName());
                return;
            }

            if(args[1].length() < this.settings().factionNameMinimumLength()) {
                sender.sendMessage(this.prefix() + this.messages().factionsNameTooShort());
                return;
            }

            if(args[1].length() > this.settings().factionNameMaximumLength()) {
                sender.sendMessage(this.prefix() + this.messages().factionsNameTooBig());
                return;
            }

            if(!this.formatting().isAlphaNumeric(args[1])) {
                sender.sendMessage(this.prefix() + this.messages().factionsNameNotAlphanumeric());
                return;
            }

            if(this.api().getFactionByName(args[1]) != null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionAlreadyExists()
                    .replace("<name>", args[1]));
                return;
            }

            String oldName = faction.getName();
            if(!faction.setName(sender, args[1], true)) return;

            this.server().broadcast(this.messages().factionsForceRenamed()
                .replace("<name>", oldName).replace("<newName>", args[1]));
        }
    }
}
