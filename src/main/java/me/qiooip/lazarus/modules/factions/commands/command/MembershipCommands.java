package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaim;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

public final class MembershipCommands {

    private MembershipCommands() {
    }

    public static final class CreateCommand extends FactionSubCommand {

        public CreateCommand(FactionsCommandContext context) {
            super(context, "create", Collections.singletonList("new"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsCreateUsage());
                return;
            }

            if(this.settings().factionNameDisallowedNames().contains(args[0].toLowerCase())) {
                sender.sendMessage(this.prefix() + this.messages().factionsBlockedFactionName());
                return;
            }

            if(args[0].length() < this.settings().factionNameMinimumLength()) {
                sender.sendMessage(this.prefix() + this.messages().factionsNameTooShort());
                return;
            }

            if(args[0].length() > this.settings().factionNameMaximumLength()) {
                sender.sendMessage(this.prefix() + this.messages().factionsNameTooBig());
                return;
            }

            if(!this.formatting().isAlphaNumeric(args[0])) {
                sender.sendMessage(this.prefix() + this.messages().factionsNameNotAlphanumeric());
                return;
            }

            if(this.api().getFactionByName(args[0]) != null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionAlreadyExists()
                    .replace("<name>", args[0]));
                return;
            }

            Player player = (Player) sender;

            if(this.api().getPlayerFaction(player) != null) {
                player.sendMessage(this.prefix() + this.messages().factionsAlreadyInFactionSelf());
                return;
            }

            if(!this.api().createPlayerFaction(args[0], player)) return;

            this.server().broadcast(this.messages().factionsCreated()
                .replace("<player>", player.getName()).replace("<name>", args[0]));
        }
    }

    public static final class DisbandCommand extends FactionSubCommand {

        public DisbandCommand(FactionsCommandContext context) {
            super(context, "disband", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(faction.getMember(player).getRole() != Role.LEADER) {
                player.sendMessage(this.prefix() + this.messages().factionsMustBeLeader());
                return;
            }

            if(!this.settings().factionDisbandWhileFrozen() && faction.isFrozen()) {
                player.sendMessage(this.prefix() + this.messages().factionsCannotDisbandWhileRegenerating());
                return;
            }

            if(faction.isRaidable() && !this.eotw().isActive()) {
                player.sendMessage(this.prefix() + this.messages().factionsDisbandRaidableDeny());
                return;
            }

            if(!this.api().disbandFaction(faction.getId(), player)) return;

            this.server().broadcast(this.messages().factionsDisbanded()
                .replace("<player>", player.getName()).replace("<name>", faction.getName()));
        }
    }

    public static final class InviteCommand extends FactionSubCommand {

        public InviteCommand(FactionsCommandContext context) {
            super(context, "invite", Collections.singletonList("inv"), null, true, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsInviteUsage());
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

            OfflinePlayer target = this.server().offlinePlayer(args[0]);
            if(!this.checkOfflinePlayer(sender, target, args[0])) return;

            FactionPlayer targetPlayer = faction.getMember(target);

            if(targetPlayer != null) {
                player.sendMessage(this.prefix() + this.messages().factionsAlreadyInFactionOthers()
                    .replace("<player>", target.getName()));
                return;
            }

            if(faction.getPlayerInvitations().contains(target.getName())) {
                player.sendMessage(this.prefix() + this.messages().factionsInviteAlreadyInvited()
                    .replace("<player>", target.getName()));
                return;
            }

            if(faction.getMembers().size() >= this.settings().factionPlayerLimit()) {
                player.sendMessage(this.prefix() + this.messages().factionsInviteFactionFull());
                return;
            }

            faction.getPlayerInvitations().add(target.getName());

            String hoverText = this.messages().factionsInviteHoverText()
                .replace("<faction>", faction.getName());

            ComponentBuilder message = new ComponentBuilder(this.messages().factionPrefix())
                .append(this.messages().factionsInvitedSelf().replace("<name>", faction.getName()))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(hoverText).create()))
                .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/f join " + faction.getName()));

            faction.sendMessage(this.prefix() + this.messages().factionsInvitedOthers()
                .replace("<player>", target.getName()));

            if(target.isOnline()) {
                this.server().sendComponent(target.getPlayer(), message.create());
            }
        }
    }

    public static final class UninviteCommand extends FactionSubCommand {

        public UninviteCommand(FactionsCommandContext context) {
            super(context, "uninvite", Collections.singletonList("uninv"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsUninviteUsage());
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

            if(args[0].equalsIgnoreCase("all")) {
                faction.getPlayerInvitations().clear();
                faction.sendMessage(this.prefix() + this.messages().factionsUninviteAll()
                    .replace("<player>", player.getName()));
                return;
            }

            if(!faction.getPlayerInvitations().contains(args[0])) {
                player.sendMessage(this.prefix() + this.messages().factionsUninviteNotInvited()
                    .replace("<player>", args[0]));
                return;
            }

            faction.getPlayerInvitations().remove(args[0]);
            faction.sendMessage(this.prefix() + this.messages().factionsUninviteUninvited()
                .replace("<player>", args[0]));
        }
    }

    public static final class JoinCommand extends FactionSubCommand {

        public JoinCommand(FactionsCommandContext context) {
            super(context, "join", Collections.singletonList("accept"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsJoinUsage());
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

            if(!faction.getPlayerInvitations().contains(player.getName()) && !faction.isOpen()) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInvited()
                    .replace("<name>", faction.getName()));
                return;
            }

            if(faction.getMembers().size() >= this.settings().factionPlayerLimit()) {
                player.sendMessage(this.prefix() + this.messages().factionsJoinFactionFull()
                    .replace("<faction>", faction.getName()));
                return;
            }

            if(!this.settings().factionJoinWhileFrozen() && faction.isFrozen()) {
                player.sendMessage(this.prefix() + this.messages().factionsCannotJoinWhileRegenerating()
                    .replace("<faction>", faction.getName()));
                return;
            }

            if(!this.api().joinFaction(player, faction)) return;

            faction.sendMessage(this.prefix() + this.messages().factionsJoined()
                .replace("<player>", player.getName()));
        }
    }

    public static final class LeaveCommand extends FactionSubCommand {

        public LeaveCommand(FactionsCommandContext context) {
            super(context, "leave", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(faction.getMember(player).getRole() == Role.LEADER) {
                player.sendMessage(this.prefix() + this.messages().factionsLeaderLeave());
                return;
            }

            if(!this.settings().factionLeaveWhileFrozen() && faction.isFrozen()) {
                player.sendMessage(this.prefix() + this.messages().factionsCannotLeaveWhileRegenerating());
                return;
            }

            FactionsClaim claim = this.claims().getClaimAt(player.getLocation());

            if(claim != null && !this.settings().factionLeaveWhileInOwnClaim() && claim.getOwner() == faction) {
                player.sendMessage(this.prefix() + this.messages().factionsCannotLeaveWhileInOwnClaim());
                return;
            }

            if(!this.api().leaveFaction(player, faction)) return;

            player.sendMessage(this.prefix() + this.messages().factionsLeftSelf()
                .replace("<name>", faction.getName()));
            faction.sendMessage(this.prefix() + this.messages().factionsLeftOthers()
                .replace("<player>", player.getName()));
        }
    }

    public static final class KickCommand extends FactionSubCommand {

        public KickCommand(FactionsCommandContext context) {
            super(context, "kick", Collections.emptyList(), null, true, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsKickUsage());
                return;
            }

            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            Role playerRole = faction.getMember(player).getRole();

            if(!playerRole.isAtLeast(Role.CAPTAIN)) {
                player.sendMessage(this.prefix() + this.messages().factionsNoPermission()
                    .replace("<role>", Role.CAPTAIN.getName()));
                return;
            }

            OfflinePlayer target = this.server().offlinePlayer(args[0]);
            if(!this.checkOfflinePlayer(sender, target, args[0])) return;

            FactionPlayer targetPlayer = faction.getMember(target);

            if(targetPlayer == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionOthers()
                    .replace("<player>", target.getName()));
                return;
            }

            if((playerRole.ordinal() - targetPlayer.getRole().ordinal()) < 1) {
                player.sendMessage(this.prefix() + this.messages().factionsNoPermissionRole()
                    .replace("<player>", target.getName()));
                return;
            }

            if(!this.api().kickPlayer(target, faction)) return;

            if(target.isOnline()) {
                target.getPlayer().sendMessage(this.prefix() + this.messages().factionsKickedSelf()
                    .replace("<name>", faction.getName()));
            }
            faction.sendMessage(this.prefix() + this.messages().factionsKickedOthers()
                .replace("<player>", target.getName()));
        }
    }

    public static final class PromoteCommand extends FactionSubCommand {

        public PromoteCommand(FactionsCommandContext context) {
            super(context, "promote", Collections.emptyList(), null, true, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsPromoteUsage());
                return;
            }

            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(faction.getMember(player).getRole() != Role.LEADER) {
                player.sendMessage(this.prefix() + this.messages().factionsMustBeLeader());
                return;
            }

            OfflinePlayer target = this.server().offlinePlayer(args[0]);
            if(!this.checkOfflinePlayer(sender, target, args[0])) return;

            if(player == target) {
                player.sendMessage(this.prefix() + this.messages().factionsCannotPromoteSelf());
                return;
            }

            FactionPlayer targetPlayer = faction.getMember(target);

            if(targetPlayer == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionOthers()
                    .replace("<player>", target.getName()));
                return;
            }

            if(targetPlayer.getRole().getPromote() == null) {
                player.sendMessage(this.prefix() + this.messages().factionsPromoteMaxPromote());
                return;
            }

            targetPlayer.setRole(targetPlayer.getRole().getPromote());

            if(this.settings().tabEnabled()) {
                this.tab().updateFactionPlayerList(faction);
            }

            faction.sendMessage(this.prefix() + this.messages().factionsPromotePromoted()
                .replace("<player>", target.getName()).replace("<role>", targetPlayer.getRole().getName()));
        }
    }

    public static final class DemoteCommand extends FactionSubCommand {

        public DemoteCommand(FactionsCommandContext context) {
            super(context, "demote", Collections.emptyList(), null, true, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsDemoteUsage());
                return;
            }

            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(faction.getMember(player).getRole() != Role.LEADER) {
                player.sendMessage(this.prefix() + this.messages().factionsMustBeLeader());
                return;
            }

            OfflinePlayer target = this.server().offlinePlayer(args[0]);
            if(!this.checkOfflinePlayer(sender, target, args[0])) return;

            if(player == target) {
                player.sendMessage(this.prefix() + this.messages().factionsCannotDemoteSelf());
                return;
            }

            FactionPlayer targetPlayer = faction.getMember(target);

            if(targetPlayer == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionOthers()
                    .replace("<player>", target.getName()));
                return;
            }

            if(targetPlayer.getRole().getDemote() == null) {
                player.sendMessage(this.prefix() + this.messages().factionsDemoteMinDemote());
                return;
            }

            targetPlayer.setRole(targetPlayer.getRole().getDemote());

            if(this.settings().tabEnabled()) {
                this.tab().updateFactionPlayerList(faction);
            }

            faction.sendMessage(this.prefix() + this.messages().factionsDemoteDemoted()
                .replace("<player>", target.getName()).replace("<role>", targetPlayer.getRole().getName()));
        }
    }

    public static final class LeaderCommand extends FactionSubCommand {

        public LeaderCommand(FactionsCommandContext context) {
            super(context, "leader", Collections.emptyList(), null, true, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsLeaderUsage());
                return;
            }

            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            FactionPlayer fplayer = faction.getMember(player);

            if(fplayer.getRole() != Role.LEADER) {
                player.sendMessage(this.prefix() + this.messages().factionsMustBeLeader());
                return;
            }

            OfflinePlayer target = this.server().offlinePlayer(args[0]);
            if(!this.checkOfflinePlayer(sender, target, args[0])) return;

            if(player == target) {
                player.sendMessage(this.prefix() + this.messages().factionsLeaderAlreadyLeader());
                return;
            }

            FactionPlayer targetPlayer = faction.getMember(target);

            if(targetPlayer == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionOthers()
                    .replace("<player>", target.getName()));
                return;
            }

            fplayer.setRole(Role.CO_LEADER);
            targetPlayer.setRole(Role.LEADER);

            if(this.settings().tabEnabled()) {
                this.tab().updateFactionPlayerList(faction);
            }

            faction.sendMessage(this.prefix() + this.messages().factionsLeaderLeaderChanged()
                .replace("<player>", player.getName()).replace("<target>", target.getName()));
        }
    }
    public static final class RenameCommand extends FactionSubCommand {

        public RenameCommand(FactionsCommandContext context) {
            super(context, "rename", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsRenameUsage());
                return;
            }

            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(faction.getMember(player).getRole() != Role.LEADER) {
                player.sendMessage(this.prefix() + this.messages().factionsMustBeLeader());
                return;
            }

            if(faction.getName().equalsIgnoreCase(args[0])) {
                sender.sendMessage(this.prefix() + this.messages().factionsRenameSameName()
                    .replace("<name>", args[0]));
                return;
            }

            if(this.settings().factionNameDisallowedNames().contains(args[0].toLowerCase())) {
                sender.sendMessage(this.prefix() + this.messages().factionsBlockedFactionName());
                return;
            }

            if(args[0].length() < this.settings().factionNameMinimumLength()) {
                sender.sendMessage(this.prefix() + this.messages().factionsNameTooShort());
                return;
            }

            if(args[0].length() > this.settings().factionNameMaximumLength()) {
                sender.sendMessage(this.prefix() + this.messages().factionsNameTooBig());
                return;
            }

            if(!this.formatting().isAlphaNumeric(args[0])) {
                sender.sendMessage(this.prefix() + this.messages().factionsNameNotAlphanumeric());
                return;
            }

            if(this.api().getFactionByName(args[0]) != null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionAlreadyExists()
                    .replace("<name>", args[0]));
                return;
            }

            String oldName = faction.getName();
            if(!faction.setName(sender, args[0], false)) return;

            this.server().broadcast(this.messages().factionsRenamed()
                .replace("<name>", oldName).replace("<newName>", args[0]));
        }
    }

}
