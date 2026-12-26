package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaim;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaimChangeReason;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelection;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelectionType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class ClaimAdminCommands {

    private ClaimAdminCommands() {
    }

    public static final class ClaimForCommand extends FactionSubCommand {

        public ClaimForCommand(FactionsCommandContext context) {
            super(context, "claimfor", "lazarus.factions.claimfor", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsClaimForUsage());
                return;
            }

            Faction faction = this.api().getAnyFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!(faction instanceof SystemFaction)) {
                sender.sendMessage(this.prefix() + this.messages().factionsClaimForNotSystemFaction());
                return;
            }

            Player player = (Player) sender;
            FactionsSelection selection = this.selections().getSelection(player);

            if(selection == null || selection.getType() != FactionsSelectionType.SYSTEM_CLAIM) {
                this.selections().toggleSelection(player, FactionsSelectionType.SYSTEM_CLAIM);
                player.sendMessage(this.prefix() + this.messages().factionsClaimForMakeASelection());
                return;
            }

            if(!selection.areBothPositionsSet()) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimForSetBothPositions());
                return;
            }

            if(!this.claims().getClaimsInSelection(selection.getPosOne(), selection.getPosTwo()).isEmpty()) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimForClaimOverlapping());
                return;
            }

            if(!this.claims().addClaim(this.claims().createClaim(faction, selection.getPosOne(),
                selection.getPosTwo()))) return;
            this.selections().removeSelection(player);

            this.server().broadcastWithPermission(this.messages().factionPrefix()
                + this.messages().factionsClaimForClaimClaimed()
                .replace("<player>", player.getName())
                .replace("<faction>", faction.getDisplayName(sender)), "lazarus.staff");
        }
    }

    public static final class ClearClaimsCommand extends FactionSubCommand {

        public ClearClaimsCommand(FactionsCommandContext context) {
            super(context, "clearclaims", "lazarus.factions.clearclaims");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsClearClaimsUsage());
                return;
            }

            Faction faction = this.api().getAnyFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!this.claims().removeAllClaims(faction, FactionsClaimChangeReason.UNCLAIM_ALL)) return;

            sender.sendMessage(this.prefix() + this.messages().factionsClearClaimsClearedSender()
                .replace("<faction>", faction.getDisplayName(sender)));

            if(!(faction instanceof PlayerFaction)) return;

            PlayerFaction playerFaction = (PlayerFaction) faction;
            playerFaction.sendMessage(this.prefix() + this.messages().factionsClearClaimsClearedFaction()
                .replace("<player>", sender.getName()));

            playerFaction.setHome(null);
            this.api().checkHomeTeleports(playerFaction,
                this.messages().factionsClearClaimsHomeTeleportCancelled());
        }
    }

    public static final class RemoveClaimCommand extends FactionSubCommand {

        public RemoveClaimCommand(FactionsCommandContext context) {
            super(context, "removeclaim", "lazarus.factions.removeclaim", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;

            FactionsClaim claim = this.claims().getClaimAt(player.getLocation());

            if(claim == null) {
                player.sendMessage(this.prefix() + this.messages().factionsRemoveClaimNoClaim());
                return;
            }

            if(!this.claims().removeClaim(claim)) return;

            player.sendMessage(this.prefix() + this.messages().factionsRemoveClaimRemovedSender()
                .replace("<faction>", claim.getOwner().getDisplayName(sender))
                .replace("<location>", this.formatting().locationNameWithoutY(claim.getCenter())));

            if(!(claim.getOwner() instanceof PlayerFaction)) return;

            PlayerFaction faction = (PlayerFaction) claim.getOwner();

            faction.sendMessage(this.prefix() + this.messages().factionsRemoveClaimRemovedFaction()
                .replace("<player>", player.getName())
                .replace("<location>", this.formatting().locationNameWithoutY(claim.getCenter())));

            if(faction.getHome() != null && claim.contains(faction.getHome())) {
                faction.setHome(null);
                this.api().checkHomeTeleports(faction,
                    this.messages().factionsUnclaimHomeTeleportCancelled());
            }
        }
    }
}
