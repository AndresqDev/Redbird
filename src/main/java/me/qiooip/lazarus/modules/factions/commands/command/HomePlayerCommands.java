package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.event.FactionSetHomeEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class HomePlayerCommands {

    private HomePlayerCommands() {
    }

    public static final class SetHomeCommand extends FactionSubCommand {

        public SetHomeCommand(FactionsCommandContext context) {
            super(context, "sethome", true);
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

            Location location = player.getLocation();

            if(this.claims().getFactionAt(location) != faction) {
                player.sendMessage(this.prefix() + this.messages().factionsSetHomeNotInOwnClaim());
                return;
            }

            faction.setHome(location);

            faction.sendMessage(this.prefix() + this.messages().factionsSetHomeHomeSet()
                .replace("<x>", String.valueOf(location.getBlockX()))
                .replace("<z>", String.valueOf(location.getBlockZ()))
                .replace("<player>", player.getName()));

            new FactionSetHomeEvent(faction, sender, location);
        }
    }

    public static final class HomeCommand extends FactionSubCommand {

        public HomeCommand(FactionsCommandContext context) {
            super(context, "home", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(faction.getHome() == null) {
                player.sendMessage(this.prefix() + this.messages().factionsHomeNotSet());
                return;
            }

            if(!this.settings().pvpProtectionCanEnterOwnClaim()
                && this.timers().isPvpProtectionActive(player)) {
                player.sendMessage(this.prefix() + this.messages().factionsHomeCannotTeleportWithPvpTimer());
                return;
            }

            if(this.timers().isCombatTagActive(player)) {
                player.sendMessage(this.prefix() + this.messages().factionsHomeCannotTeleportInCombat());
                return;
            }

            Faction factionAt = this.claims().getFactionAt(player.getLocation());

            if(factionAt.isSafezone()) {
                this.formatting().teleportWithChunkLoad(player, faction.getHome());
                player.sendMessage(this.prefix() + this.messages().factionsHomeTeleported());
                return;
            }

            boolean isEnemyTerritory = faction != factionAt && factionAt instanceof PlayerFaction;

            if(this.settings().denyHomeTeleportFromEnemyTerritory() && isEnemyTerritory) {
                player.sendMessage(this.prefix() + this.messages().factionsHomeCannotTeleportInEnemyTerritory());
                return;
            }

            if(this.timers().isHomeTimerActive(player)) {
                player.sendMessage(this.prefix() + this.messages().factionsHomeCannotTeleportAlreadyTeleporting());
                return;
            }

            int delay = isEnemyTerritory
                ? this.settings().homeWarmupEnemyTerritory()
                : this.settings().homeWarmup(player.getWorld().getEnvironment());

            this.timers().activateHomeTimer(player, delay, faction.getHome());

            player.sendMessage(this.prefix() + this.messages().factionsHomeTaskStarted()
                .replace("<seconds>", String.valueOf(delay)));
        }
    }

    public static final class StuckCommand extends FactionSubCommand {

        public StuckCommand(FactionsCommandContext context) {
            super(context, "stuck", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;

            if(player.getWorld().getEnvironment() != Environment.NORMAL) {
                player.sendMessage(this.prefix() + this.messages().factionsStuckOnlyInOverworld());
                return;
            }

            Faction faction = this.claims().getFactionAt(player.getLocation());

            if(!(faction instanceof PlayerFaction) && !(faction instanceof WarzoneFaction)) {
                player.sendMessage(this.prefix() + this.messages().factionsStuckOnlyFromEnemyClaims());
                return;
            }

            PlayerFaction playerFaction = this.api().getPlayerFaction(player);

            if(playerFaction != null && playerFaction == faction) {
                player.sendMessage(this.prefix() + this.messages().factionsStuckInOwnClaim());
                return;
            }

            if(this.timers().isStuckTimerActive(player)) {
                player.sendMessage(this.prefix() + this.messages().factionsStuckAlreadyTeleporting());
                return;
            }

            this.api().setStuckInitialLocation(player, player.getLocation());

            Location safeLocation = this.claims().getSafeLocation(player);
            safeLocation.setPitch(player.getLocation().getPitch());
            safeLocation.setYaw(player.getLocation().getYaw());

            this.timers().activateStuckTimer(player, safeLocation);

            player.sendMessage(this.prefix() + this.messages().factionsStuckTaskStarted()
                .replace("<time>", this.formatting().formatTimeSecondsToMinutes(
                    this.settings().factionStuckWarmup())));
        }
    }
}
