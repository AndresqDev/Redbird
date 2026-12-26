package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaim;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaimChangeReason;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelectionType;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

public final class ClaimPlayerCommands {

    private ClaimPlayerCommands() {
    }

    public static final class ClaimCommand extends FactionSubCommand {

        public ClaimCommand(FactionsCommandContext context) {
            super(context, "claim", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(!faction.getMember(player).getRole().isAtLeast(Role.CO_LEADER)) {
                player.sendMessage(this.prefix() + this.messages().factionsNoPermission()
                    .replace("<role>", Role.CO_LEADER.getName()));
                return;
            }

            int claimCount = faction.getClaims().size();

            if(claimCount >= this.settings().factionMaxClaims()) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimMaxClaimsExceeded());
                return;
            }

            if(claimCount >= faction.getMembers().size() * this.settings().factionClaimsPerPlayer()) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimMaxClaimsExceeded());
                return;
            }

            if(player.getWorld().getEnvironment() != Environment.NORMAL) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimCanClaimOnlyInOverworld());
                return;
            }

            if(player.getInventory().firstEmpty() == -1) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimInventoryFull());
                return;
            }

            Location location = player.getLocation();
            int warzone = this.settings().warzoneRadius(Environment.NORMAL);

            if(Math.abs(location.getBlockX()) <= warzone && Math.abs(location.getBlockZ()) <= warzone) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimSpawnTooClose()
                    .replace("<amount>", String.valueOf(warzone)));
                return;
            }

            this.selections().toggleSelection(player, FactionsSelectionType.CLAIM);
            player.sendMessage(this.prefix() + this.messages().factionsClaimClaimingWandReceived());
        }
    }

    public static final class ClaimChunkCommand extends FactionSubCommand {

        public ClaimChunkCommand(FactionsCommandContext context) {
            super(context, "claimchunk", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(!faction.getMember(player).getRole().isAtLeast(Role.CO_LEADER)) {
                player.sendMessage(this.prefix() + this.messages().factionsNoPermission()
                    .replace("<role>", Role.CO_LEADER.getName()));
                return;
            }

            int claimCount = faction.getClaims().size();

            if(claimCount >= this.settings().factionMaxClaims()) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimMaxClaimsExceeded());
                return;
            }

            if(claimCount >= faction.getMembers().size() * this.settings().factionClaimsPerPlayer()) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimMaxClaimsExceeded());
                return;
            }

            if(player.getWorld().getEnvironment() != Environment.NORMAL) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimCanClaimOnlyInOverworld());
                return;
            }

            Chunk chunk = player.getLocation().getChunk();

            int x1 = chunk.getX() * 16;
            int x2 = x1 + 15;
            int z1 = chunk.getZ() * 16;
            int z2 = z1 + 15;

            FactionsClaim claim = this.claims().createClaim(faction, chunk.getWorld(), x1, x2, z1, z2);

            if(!this.claims().isSelectionConnected(faction, claim)) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimClaimNotConnected());
                return;
            }

            if(!this.claims().canClaimSelection(faction, claim, player, true)) return;

            int price = this.claims().getClaimPrice(faction, claim.sizeX() * claim.sizeZ());

            if(faction.getBalance() < price) {
                player.sendMessage(this.prefix() + this.messages().factionsClaimNotEnoughMoney());
                return;
            }

            if(!this.claims().addClaim(claim)) return;
            faction.removeBalance(price);

            faction.sendMessage(this.prefix() + this.messages().factionsClaimClaimClaimed()
                .replace("<location1>", this.formatting().locationNameWithoutY(claim.getMinimumPoint()))
                .replace("<location2>", this.formatting().locationNameWithoutY(claim.getMaximumPoint()))
                .replace("<player>", player.getName()));
        }
    }

    public static final class UnclaimCommand extends FactionSubCommand {

        public UnclaimCommand(FactionsCommandContext context) {
            super(context, "unclaim", true);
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
                player.sendMessage(this.prefix() + this.messages().factionsNoPermission()
                    .replace("<role>", Role.LEADER.getName()));
                return;
            }

            if(faction.getClaims().size() == 0) {
                player.sendMessage(this.prefix() + this.messages().factionsUnclaimNoClaims());
                return;
            }

            FactionsClaim claim = this.claims().getClaimAt(player.getLocation());

            if(claim == null || claim.getOwner() != faction) {
                player.sendMessage(this.prefix() + this.messages().factionsUnclaimNotOwner());
                return;
            }

            if(!this.settings().factionUnclaimWhileFrozen() && faction.isFrozen()) {
                player.sendMessage(this.prefix() + this.messages().factionsCannotUnclaimWhileRegenerating());
                return;
            }

            if(!this.claims().removeClaim(claim)) return;

            if(faction.getHome() != null && claim.contains(faction.getHome())) {
                faction.setHome(null);
                this.api().checkHomeTeleports(faction,
                    this.messages().factionsUnclaimHomeTeleportCancelled());
            }

            faction.sendMessage(this.prefix() + this.messages().factionsUnclaimed()
                .replace("<player>", player.getName())
                .replace("<location>", this.formatting().locationNameWithoutY(claim.getCenter())));
        }
    }

    public static final class UnclaimAllCommand extends FactionSubCommand {

        public UnclaimAllCommand(FactionsCommandContext context) {
            super(context, "unclaimall", true);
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
                player.sendMessage(this.prefix() + this.messages().factionsNoPermission()
                    .replace("<role>", Role.LEADER.getName()));
                return;
            }

            if(faction.getClaims().size() == 0) {
                player.sendMessage(this.prefix() + this.messages().factionsUnclaimAllNoClaims());
                return;
            }

            if(!this.settings().factionUnclaimWhileFrozen() && faction.isFrozen()) {
                player.sendMessage(this.prefix() + this.messages().factionsCannotUnclaimAllWhileRegenerating());
                return;
            }

            if(!this.claims().removeAllClaims(faction, FactionsClaimChangeReason.UNCLAIM_ALL)) return;

            faction.setHome(null);
            this.api().checkHomeTeleports(faction,
                this.messages().factionsUnclaimAllHomeTeleportCancelled());

            faction.sendMessage(this.prefix() + this.messages().factionsUnclaimedAll()
                .replace("<player>", player.getName()));
        }
    }

    public static final class MapCommand extends FactionSubCommand {

        public MapCommand(FactionsCommandContext context) {
            super(context, "map", Collections.emptyList(), null, true, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            this.claims().showFactionMap(player);
        }
    }
}
