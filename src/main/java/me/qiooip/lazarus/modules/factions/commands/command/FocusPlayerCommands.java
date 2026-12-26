package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class FocusPlayerCommands {

    private FocusPlayerCommands() {
    }

    public static final class FocusCommand extends FactionSubCommand {

        public FocusCommand(FactionsCommandContext context) {
            super(context, "focus", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsFocusUsage());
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

            if(faction == targetFaction || faction.isAlly(targetFaction)) {
                player.sendMessage(this.prefix() + this.messages().factionsFocusCannotFocus());
                return;
            }

            if(faction.isFocusing(targetFaction)) {
                player.sendMessage(this.prefix() + this.messages().factionsFocusAlreadyFocusing()
                    .replace("<faction>", targetFaction.getName()));
                return;
            }

            faction.focusFaction(targetFaction);
            this.messages().factionsFocusFocused().forEach(line -> faction.sendMessage(
                line.replace("<faction>", targetFaction.getName())));
        }
    }

    public static final class UnfocusCommand extends FactionSubCommand {

        public UnfocusCommand(FactionsCommandContext context) {
            super(context, "unfocus", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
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

            if(faction.getFocusedFaction() == null) {
                player.sendMessage(this.prefix() + this.messages().factionsUnfocusNotFocusing());
                return;
            }

            PlayerFaction target = faction.getFocusedAsFaction();

            if(target == null) {
                player.sendMessage(this.prefix() + this.messages().factionsUnfocusFactionDoesntExist());
                faction.setFocusedFaction(null);
                return;
            }

            faction.unfocusFaction(target);
            player.sendMessage(this.prefix() + this.messages().factionsUnfocusUnfocused()
                .replace("<faction>", target.getName()));
        }
    }
}
