package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class SettingsPlayerCommands {

    private SettingsPlayerCommands() {
    }

    public static final class OpenCommand extends FactionSubCommand {

        public OpenCommand(FactionsCommandContext context) {
            super(context, "open", true);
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

            long diff = faction.getOpenChangeCooldown() - System.currentTimeMillis();

            if(diff >= 0) {
                player.sendMessage(this.prefix() + this.messages().factionsOpenCooldown()
                    .replace("<time>", this.formatting().formatDurationWords(diff)));
                return;
            }

            faction.setOpenStatus(!faction.isOpen());

            this.server().broadcast(faction.isOpen()
                ? this.messages().factionsOpenOpened().replace("<name>", faction.getName())
                : this.messages().factionsOpenClosed().replace("<name>", faction.getName()));
        }
    }

    public static final class FriendlyFireCommand extends FactionSubCommand {

        public FriendlyFireCommand(FactionsCommandContext context) {
            super(context, "friendlyfire", java.util.Collections.singletonList("ff"), null, true, false);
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

            faction.setFriendlyFire(!faction.isFriendlyFire());

            faction.sendMessage(this.prefix() + (faction.isFriendlyFire()
                ? this.messages().factionsFriendlyFireToggledOn()
                : this.messages().factionsFriendlyFireToggledOff()));
        }
    }

    public static final class AutoReviveCommand extends FactionSubCommand {

        public AutoReviveCommand(FactionsCommandContext context) {
            super(context, "autorevive", true);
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

            faction.setAutoRevive(!faction.isAutoRevive());

            faction.sendMessage(this.prefix() + (faction.isAutoRevive()
                ? this.messages().factionsAutoReviveEnabled()
                : this.messages().factionsAutoReviveDisabled())
                .replace("<player>", player.getName()));
        }
    }
}
