package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

public final class EconomyPlayerCommands {

    private EconomyPlayerCommands() {
    }

    public static final class BalanceCommand extends FactionSubCommand {

        public BalanceCommand(FactionsCommandContext context) {
            super(context, "balance", Collections.singletonList("bal"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            player.sendMessage(this.prefix() + this.messages().factionsBalanceMessage()
                .replace("<amount>", String.valueOf(faction.getBalance())));
        }
    }

    public static final class DepositCommand extends FactionSubCommand {

        public DepositCommand(FactionsCommandContext context) {
            super(context, "deposit", Collections.singletonList("d"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsDepositUsage());
                return;
            }

            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            int balance = this.economy().getBalance(player);
            int amount;

            if(args[0].equalsIgnoreCase("all")) {
                amount = balance;
            } else {
                if(!this.checkNumber(sender, args[0])) return;
                amount = Math.abs(Integer.parseInt(args[0]));
            }

            if(amount > balance) {
                player.sendMessage(this.prefix() + this.messages().factionsDepositNotEnoughMoney()
                    .replace("<amount>", String.valueOf(balance)));
                return;
            }

            if(amount == 0) {
                player.sendMessage(this.prefix() + this.messages().factionsDepositCanNotDepositZero());
                return;
            }

            this.economy().removeBalance(player, amount);
            faction.addBalance(amount);

            faction.sendMessage(this.prefix() + this.messages().factionsDepositDeposited()
                .replace("<player>", player.getName())
                .replace("<amount>", String.valueOf(amount)));
        }
    }

    public static final class WithdrawCommand extends FactionSubCommand {

        public WithdrawCommand(FactionsCommandContext context) {
            super(context, "withdraw", Collections.singletonList("w"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsWithdrawUsage());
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

            int amount;

            if(args[0].equalsIgnoreCase("all")) {
                amount = faction.getBalance();
            } else {
                if(!this.checkNumber(sender, args[0])) return;
                amount = Math.abs(Integer.parseInt(args[0]));
            }

            if(amount > faction.getBalance()) {
                player.sendMessage(this.prefix() + this.messages().factionsWithdrawNotEnoughMoney()
                    .replace("<amount>", String.valueOf(faction.getBalance())));
                return;
            }

            this.economy().addBalance(player, amount);
            faction.removeBalance(amount);

            faction.sendMessage(this.prefix() + this.messages().factionsWithdrawWithdrawn()
                .replace("<player>", player.getName())
                .replace("<amount>", String.valueOf(amount)));
        }
    }
}
