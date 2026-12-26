package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

public final class UtilityAdminCommands {

    private UtilityAdminCommands() {
    }

    public static final class ChatSpyCommand extends FactionSubCommand {

        public ChatSpyCommand(FactionsCommandContext context) {
            super(context, "chatspy", Collections.singletonList("socialspy"),
                "lazarus.factions.chatspy", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            this.api().toggleChatSpy(player);
        }
    }

    public static final class SaveCommand extends FactionSubCommand {

        public SaveCommand(FactionsCommandContext context) {
            super(context, "save", Collections.emptyList(), "lazarus.factions.save", false, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            this.log().log("&3===&b=============================================&3===");

            this.api().saveFactions(true, false);
            this.api().savePlayers(true);
            this.claims().saveClaims(true);

            this.log().log("&3===&b=============================================&3===");

            sender.sendMessage(this.messages().factionPrefix() + this.messages().factionsSaved());
        }
    }

    public static final class TpHereCommand extends FactionSubCommand {

        public TpHereCommand(FactionsCommandContext context) {
            super(context, "tphere", Collections.singletonList("teleporthere"),
                "lazarus.factions.tphere", true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 1) {
                sender.sendMessage(this.prefix() + this.messages().factionsTpHereUsage());
                return;
            }

            PlayerFaction faction = this.api().searchForFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            Player player = (Player) sender;

            faction.getOnlinePlayers().forEach(online -> {
                if(!online.teleport(player)) return;

                online.sendMessage(this.prefix() + this.messages().factionsTpHereTeleportedFaction()
                    .replace("<player>", player.getName()));
            });

            player.sendMessage(this.prefix() + this.messages().factionsTpHereTeleportedSender()
                .replace("<faction>", faction.getName()));
        }
    }
}
