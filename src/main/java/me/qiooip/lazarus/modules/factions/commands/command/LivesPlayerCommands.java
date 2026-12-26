package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsProfiles;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

public final class LivesPlayerCommands {

    private LivesPlayerCommands() {
    }

    public static final class LivesCommand extends FactionSubCommand {

        public LivesCommand(FactionsCommandContext context) {
            super(context, "lives");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                if(!this.checkConsoleSender(sender)) return;

                Player player = (Player) sender;
                PlayerFaction faction = this.api().getPlayerFaction(player);

                if(faction == null) {
                    player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                    return;
                }

                player.sendMessage(this.prefix() + this.messages().factionsLivesSelf()
                    .replace("<amount>", String.valueOf(faction.getLives())));
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            sender.sendMessage(this.prefix() + this.messages().factionsLivesOthers()
                .replace("<faction>", faction.getName(sender))
                .replace("<amount>", String.valueOf(faction.getLives())));
        }
    }

    public static final class LivesDepositCommand extends FactionSubCommand {

        public LivesDepositCommand(FactionsCommandContext context) {
            super(context, "livesdeposit", Collections.singletonList("depositlives"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsLivesDepositUsage());
                return;
            }

            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(!this.checkNumber(sender, args[0])) return;

            FactionsCommandsProfiles.LivesAccount account = this.profiles().account(player);

            int amount = Math.abs(Integer.parseInt(args[0]));

            if(account.getLives() < amount) {
                player.sendMessage(this.prefix() + this.messages().factionsLivesDepositNotEnoughLives()
                    .replace("<amount>", String.valueOf(account.getLives())));
                return;
            }

            account.setLives(account.getLives() - amount);
            faction.setLives(faction.getLives() + amount);

            faction.sendMessage(this.prefix() + this.messages().factionsLivesDeposited()
                .replace("<player>", player.getName())
                .replace("<amount>", String.valueOf(amount)));
        }
    }

    public static final class LivesWithdrawCommand extends FactionSubCommand {

        public LivesWithdrawCommand(FactionsCommandContext context) {
            super(context, "liveswithdraw", Collections.singletonList("withdrawlives"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsLivesWithdrawUsage());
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

            if(!this.checkNumber(sender, args[0])) return;

            int amount = Math.abs(Integer.parseInt(args[0]));

            if(faction.getLives() < amount) {
                player.sendMessage(this.prefix() + this.messages().factionsLivesWithdrawNotEnoughLives());
                return;
            }

            FactionsCommandsProfiles.LivesAccount account = this.profiles().account(player);

            faction.setLives(faction.getLives() - amount);
            account.setLives(account.getLives() + amount);

            faction.sendMessage(this.prefix() + this.messages().factionsLivesWithdrawn()
                .replace("<player>", player.getName())
                .replace("<amount>", String.valueOf(amount)));
        }
    }

    public static final class LivesReviveCommand extends FactionSubCommand {

        public LivesReviveCommand(FactionsCommandContext context) {
            super(context, "livesrevive", Collections.singletonList("revive"), null, true, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsLivesReviveUsage());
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

            if(faction.getMember(target.getUniqueId()) == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionOthers()
                    .replace("<player>", target.getName()));
                return;
            }

            if(!this.deathban().isDeathBanned(target.getUniqueId())) {
                player.sendMessage(this.prefix() + this.messages().factionsLivesReviveNotDeathbanned()
                    .replace("<target>", target.getName()));
                return;
            }

            if(faction.getLives() <= 0) {
                player.sendMessage(this.prefix() + this.messages().factionsLivesReviveNotEnoughLives());
                return;
            }

            faction.setLives(faction.getLives() - 1);
            this.deathban().revivePlayer(target.getUniqueId());

            faction.sendMessage(this.prefix() + this.messages().factionsLivesRevived()
                .replace("<player>", player.getName()).replace("<target>", target.getName()));
        }
    }
}
