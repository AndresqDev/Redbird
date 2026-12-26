package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.command.CommandSender;

public final class StatsAdminCommands {

    private StatsAdminCommands() {
    }

    public static final class SetBalanceCommand extends FactionSubCommand {

        public SetBalanceCommand(FactionsCommandContext context) {
            super(context, "setbalance", "lazarus.factions.setbalance");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsSetBalanceUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!this.checkNumber(sender, args[1])) return;

            int amount = Math.abs(Integer.parseInt(args[1]));

            faction.changeBalance(amount);

            sender.sendMessage(this.prefix() + this.messages().factionsSetBalanceChangedSender()
                .replace("<faction>", faction.getName())
                .replace("<amount>", String.valueOf(amount)));

            faction.sendMessage(this.prefix() + this.messages().factionsSetBalanceChangedFaction()
                .replace("<player>", sender.getName())
                .replace("<amount>", String.valueOf(amount)));
        }
    }

    public static final class SetKillsCommand extends FactionSubCommand {

        public SetKillsCommand(FactionsCommandContext context) {
            super(context, "setkills", "lazarus.factions.setkills");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsSetKillsUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!this.checkNumber(sender, args[1])) return;
            int amount = Math.abs(Integer.parseInt(args[1]));

            faction.changeKills(amount);

            String stringAmount = String.valueOf(amount);

            sender.sendMessage(this.prefix() + this.messages().factionsSetKillsChangedSender()
                .replace("<faction>", faction.getName())
                .replace("<amount>", stringAmount));

            faction.sendMessage(this.prefix() + this.messages().factionsSetKillsChangedFaction()
                .replace("<player>", sender.getName())
                .replace("<amount>", stringAmount));
        }
    }

    public static final class SetLivesCommand extends FactionSubCommand {

        public SetLivesCommand(FactionsCommandContext context) {
            super(context, "setlives", "lazarus.factions.setlives");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsSetLivesUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!this.checkNumber(sender, args[1])) return;
            int amount = Math.abs(Integer.parseInt(args[1]));

            faction.setLives(amount);

            String stringAmount = String.valueOf(amount);

            sender.sendMessage(this.prefix() + this.messages().factionsSetLivesChangedSender()
                .replace("<faction>", faction.getName())
                .replace("<amount>", stringAmount));

            faction.sendMessage(this.prefix() + this.messages().factionsSetLivesChangedFaction()
                .replace("<player>", sender.getName())
                .replace("<amount>", stringAmount));
        }
    }

    public static final class SetPointsCommand extends FactionSubCommand {

        public SetPointsCommand(FactionsCommandContext context) {
            super(context, "setpoints", "lazarus.factions.setpoints");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsSetPointsUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!this.checkNumber(sender, args[1])) return;
            int amount = Integer.parseInt(args[1]);

            faction.changePoints(amount);

            sender.sendMessage(this.prefix() + this.messages().factionsSetPointsChangedSender()
                .replace("<faction>", faction.getName())
                .replace("<amount>", String.valueOf(amount)));

            faction.sendMessage(this.prefix() + this.messages().factionsSetPointsChangedFaction()
                .replace("<player>", sender.getName())
                .replace("<amount>", String.valueOf(amount)));
        }
    }
}
