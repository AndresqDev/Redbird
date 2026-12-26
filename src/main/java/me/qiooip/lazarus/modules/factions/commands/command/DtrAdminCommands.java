package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.command.CommandSender;

import java.util.Collections;

public final class DtrAdminCommands {

    private DtrAdminCommands() {
    }

    public static final class AddDtrCommand extends FactionSubCommand {

        public AddDtrCommand(FactionsCommandContext context) {
            super(context, "adddtr", Collections.singletonList("dtradd"), "lazarus.factions.dtr");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsAddDtrUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!this.formatting().isDouble(args[1])) {
                sender.sendMessage(this.prefix() + this.messages().commandsInvalidNumber());
                return;
            }

            faction.setDtr(faction.getDtr() + Double.parseDouble(args[1]));

            sender.sendMessage(this.prefix() + this.messages().factionsAddDtrChangedSender()
                .replace("<faction>", faction.getName()).replace("<value>", faction.getDtrString()));

            faction.sendMessage(this.prefix() + this.messages().factionsAddDtrChangedFaction()
                .replace("<player>", sender.getName()).replace("<dtr>", faction.getDtrString()));
        }
    }

    public static final class RemoveDtrCommand extends FactionSubCommand {

        public RemoveDtrCommand(FactionsCommandContext context) {
            super(context, "removedtr", Collections.singletonList("dtrremove"), "lazarus.factions.dtr");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsRemoveDtrUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!this.formatting().isDouble(args[1])) {
                sender.sendMessage(this.prefix() + this.messages().commandsInvalidNumber());
                return;
            }

            faction.setDtr(faction.getDtr() - Double.parseDouble(args[1]));

            sender.sendMessage(this.prefix() + this.messages().factionsRemoveDtrChangedSender()
                .replace("<faction>", faction.getName()).replace("<value>", faction.getDtrString()));

            faction.sendMessage(this.prefix() + this.messages().factionsRemoveDtrChangedFaction()
                .replace("<player>", sender.getName()).replace("<dtr>", faction.getDtrString()));
        }
    }

    public static final class SetDtrCommand extends FactionSubCommand {

        public SetDtrCommand(FactionsCommandContext context) {
            super(context, "setdtr", Collections.singletonList("dtrset"), "lazarus.factions.dtr");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsSetDtrUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!this.formatting().isDouble(args[1])) {
                sender.sendMessage(this.prefix() + this.messages().commandsInvalidNumber());
                return;
            }

            faction.setDtr(Double.parseDouble(args[1]));

            sender.sendMessage(this.prefix() + this.messages().factionsSetDtrChangedSender()
                .replace("<faction>", faction.getName()).replace("<value>", faction.getDtrString()));

            faction.sendMessage(this.prefix() + this.messages().factionsSetDtrChangedFaction()
                .replace("<player>", sender.getName()).replace("<dtr>", faction.getDtrString()));
        }
    }

    public static final class SetFreezeCommand extends FactionSubCommand {

        public SetFreezeCommand(FactionsCommandContext context) {
            super(context, "setfreeze", Collections.singletonList("setregen"), "lazarus.factions.setfreeze");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsSetFreezeUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            int duration = this.formatting().parseSeconds(args[1]);

            if(duration == -1) {
                sender.sendMessage(this.messages().prefix() + this.messages().commandsInvalidDuration());
                return;
            }

            this.timers().cancelFactionFreeze(faction);

            if(duration == 0) {
                this.timers().addDtrRegen(faction, faction.getDtr());
            } else {
                this.timers().activateFactionFreeze(faction, duration);
            }

            String time = this.formatting().formatDurationWords(duration * 1000L);

            sender.sendMessage(this.prefix() + this.messages().factionsSetFreezeChangedSender()
                .replace("<faction>", faction.getName())
                .replace("<time>", time));

            faction.sendMessage(this.prefix() + this.messages().factionsSetFreezeChangedFaction()
                .replace("<player>", sender.getName())
                .replace("<time>", time));
        }
    }

    public static final class ThawCommand extends FactionSubCommand {

        public ThawCommand(FactionsCommandContext context) {
            super(context, "thaw", "lazarus.factions.thaw");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 1) {
                sender.sendMessage(this.prefix() + this.messages().factionsThawUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            this.timers().cancelFactionFreeze(faction);
            this.timers().addDtrRegen(faction, faction.getDtr());

            sender.sendMessage(this.prefix() + this.messages().factionsThawChangedSender()
                .replace("<faction>", faction.getName()));

            faction.sendMessage(this.prefix() + this.messages().factionsThawChangedFaction()
                .replace("<player>", sender.getName()));
        }
    }
}
