package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.type.KothFaction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.SystemType;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class SystemAdminCommands {

    private SystemAdminCommands() {
    }

    public static final class AbilitiesCommand extends FactionSubCommand {

        public AbilitiesCommand(FactionsCommandContext context) {
            super(context, "abilities", Collections.singletonList("ability"), "lazarus.factions.abilities");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsAbilitiesUsage());
                return;
            }

            Faction faction = this.api().getFactionByName(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!(faction instanceof SystemFaction)) {
                sender.sendMessage(this.prefix() + this.messages().factionsAbilitiesNotSystemFaction());
                return;
            }

            SystemFaction systemFaction = (SystemFaction) faction;
            systemFaction.setAbilities(!systemFaction.isAbilities());

            sender.sendMessage(this.prefix() + (systemFaction.isAbilities()
                ? this.messages().factionsAbilitiesEnabled()
                : this.messages().factionsAbilitiesDisabled())
                .replace("<faction>", systemFaction.getDisplayName(sender)));
        }
    }

    public static final class ColorCommand extends FactionSubCommand {

        public ColorCommand(FactionsCommandContext context) {
            super(context, "color", "lazarus.factions.color");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsColorUsage());
                return;
            }

            Faction faction = this.api().getFactionByName(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!(faction instanceof SystemFaction)) {
                sender.sendMessage(this.prefix() + this.messages().factionsColorNotSystemFaction());
                return;
            }

            String color = args[1].toLowerCase();

            if(!this.isColorStringValid(color)) {
                sender.sendMessage(this.prefix() + this.messages().factionsColorDoesntExist()
                    .replace("<color>", args[1]));
                return;
            }

            String oldColoredName = faction.getDisplayName(sender);

            SystemFaction systemFaction = (SystemFaction) faction;
            systemFaction.setColor(this.formatting().translate(color));

            if(systemFaction instanceof KothFaction) {
                this.koth().setupKothColor(systemFaction.getName());
            }

            sender.sendMessage(this.prefix() + this.messages().factionsColorChanged()
                .replace("<faction>", oldColoredName)
                .replace("<color>", faction.getDisplayName(sender)));
        }

        private boolean isColorStringValid(String value) {
            if(value.length() % 2 != 0) return false;

            String[] colorParts = new String[value.length() / 2];

            int count = 0;

            for(int i = 0; i < value.length(); i += 2) {
                colorParts[count] = value.substring(i, i + 2);
                count++;
            }

            for(String colorPart : colorParts) {
                if(colorPart.charAt(0) != '&') return false;
                if(ChatColor.getByChar(colorPart.charAt(1)) == null) return false;
            }

            return true;
        }
    }

    public static final class DeathbanCommand extends FactionSubCommand {

        public DeathbanCommand(FactionsCommandContext context) {
            super(context, "deathban", "lazarus.factions.deathban");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsDeathbanUsage());
                return;
            }

            Faction faction = this.api().getFactionByName(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!(faction instanceof SystemFaction)) {
                sender.sendMessage(this.prefix() + this.messages().factionsDeathbanNotSystemFaction());
                return;
            }

            faction.setDeathban(!faction.isDeathban());

            sender.sendMessage(this.prefix() + this.messages().factionsDeathbanChanged()
                .replace("<faction>", faction.getDisplayName(sender))
                .replace("<deathban>", faction.getDeathbanString()));
        }
    }

    public static final class EnderpearlsCommand extends FactionSubCommand {

        public EnderpearlsCommand(FactionsCommandContext context) {
            super(context, "enderpearls", java.util.Arrays.asList("enderpearl", "ep"),
                "lazarus.factions.enderpearls");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsEnderpearlsUsage());
                return;
            }

            Faction faction = this.api().getFactionByName(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!(faction instanceof SystemFaction)) {
                sender.sendMessage(this.prefix() + this.messages().factionsEnderpearlsNotSystemFaction());
                return;
            }

            SystemFaction systemFaction = (SystemFaction) faction;
            systemFaction.setEnderpearls(!systemFaction.isEnderpearls());

            sender.sendMessage(this.prefix() + (systemFaction.isEnderpearls()
                ? this.messages().factionsEnderpearlsEnabled()
                : this.messages().factionsEnderpearlsDisabled())
                .replace("<faction>", systemFaction.getDisplayName(sender)));
        }
    }

    public static final class SafezoneCommand extends FactionSubCommand {

        public SafezoneCommand(FactionsCommandContext context) {
            super(context, "safezone", "lazarus.factions.safezone");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsSafezoneUsage());
                return;
            }

            Faction faction = this.api().getFactionByName(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!(faction instanceof SystemFaction)) {
                sender.sendMessage(this.prefix() + this.messages().factionsSafezoneNotSystemFaction());
                return;
            }

            SystemFaction systemFaction = (SystemFaction) faction;
            systemFaction.setSafezone(!systemFaction.isSafezone());

            ChatColor color = systemFaction.isSafezone() ? ChatColor.GREEN : ChatColor.RED;

            sender.sendMessage(this.prefix() + this.messages().factionsSafezoneChanged()
                .replace("<faction>", faction.getDisplayName(sender))
                .replace("<safezone>", color.toString() + systemFaction.isSafezone()));
        }
    }

    public static final class SystemCreateCommand extends FactionSubCommand {

        public SystemCreateCommand(FactionsCommandContext context) {
            super(context, "systemcreate", Collections.singletonList("createsystem"),
                "lazarus.factions.systemcreate");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsSystemCreateUsage());
                return;
            }

            if(this.api().getFactionByName(args[0]) != null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionAlreadyExists()
                    .replace("<name>", args[0]));
                return;
            }

            if(this.api().createSystemFaction(args[0], SystemType.DEFAULT, sender) == null) return;

            sender.sendMessage(this.prefix() + this.messages().factionsSystemCreated()
                .replace("<name>", args[0]));
        }
    }

    public static final class SystemListCommand extends FactionSubCommand {

        public SystemListCommand(FactionsCommandContext context) {
            super(context, "systemlist", Collections.singletonList("listsystem"),
                "lazarus.factions.systemlist");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            List<Faction> factions = this.api().getFactions().values().stream()
                .filter(faction -> faction instanceof SystemFaction)
                .sorted(Comparator.comparing(faction -> faction.getClass().getSimpleName()))
                .collect(Collectors.toList());

            this.messages().factionsSystemListHeader().forEach(line -> sender.sendMessage(line
                .replace("<count>", String.valueOf(factions.size()))));

            for(int i = 0; i < factions.size(); i++) {
                SystemFaction faction = (SystemFaction) factions.get(i);

                sender.sendMessage(this.messages().factionsSystemListFactionFormat()
                    .replace("<number>", String.valueOf(i + 1))
                    .replace("<name>", faction.getName(sender)));
            }

            sender.sendMessage(this.messages().factionsSystemListFooter());
        }
    }

    public static final class SystemRenameCommand extends FactionSubCommand {

        public SystemRenameCommand(FactionsCommandContext context) {
            super(context, "systemrename", Collections.singletonList("renamesystem"),
                "lazarus.factions.systemrename");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 2) {
                sender.sendMessage(this.prefix() + this.messages().factionsSystemRenameUsage());
                return;
            }

            Faction faction = this.api().getFactionByName(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!(faction instanceof SystemFaction)) {
                sender.sendMessage(this.prefix() + this.messages().factionsSystemRenameNotSystemFaction());
                return;
            }

            if(faction.getClass() != SystemFaction.class) {
                sender.sendMessage(this.prefix() + this.messages().factionsSystemRenameCannotRenameThisType());
                return;
            }

            if(faction.getName().equalsIgnoreCase(args[1])) {
                sender.sendMessage(this.prefix() + this.messages().factionsSystemRenameSameName()
                    .replace("<name>", args[1]));
                return;
            }

            if(this.api().getFactionByName(args[1]) != null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionAlreadyExists()
                    .replace("<name>", args[1]));
                return;
            }

            String oldName = faction.getName(sender);

            if(!faction.setName(sender, args[1], true)) return;

            sender.sendMessage(this.prefix() + this.messages().factionsSystemRenamed()
                .replace("<faction>", oldName)
                .replace("<name>", ((SystemFaction) faction).getColor() + args[1]));
        }
    }

    public static final class RemoveCommand extends FactionSubCommand {

        public RemoveCommand(FactionsCommandContext context) {
            super(context, "remove", "lazarus.factions.remove");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsRemoveUsage());
                return;
            }

            Faction faction = this.api().getAnyFaction(args[0]);

            if(faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(!(faction instanceof PlayerFaction) && faction.getClass() != SystemFaction.class) {
                sender.sendMessage(this.prefix() + this.messages().factionsRemoveCannotRemoveThisType());
                return;
            }

            if(!this.api().disbandFaction(faction.getId(), sender)) return;

            sender.sendMessage(this.prefix() + this.messages().factionsRemovedSender()
                .replace("<faction>", faction.getDisplayName(sender)));

            if(faction instanceof PlayerFaction) {
                PlayerFaction playerFaction = (PlayerFaction) faction;
                playerFaction.sendMessage(this.prefix() + this.messages().factionsRemovedFaction()
                    .replace("<player>", sender.getName()));
            }
        }
    }
}
