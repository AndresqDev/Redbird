package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLeaderboards;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class InfoPlayerCommands {

    private InfoPlayerCommands() {
    }

    public static final class HelpCommand extends FactionSubCommand {

        public HelpCommand(FactionsCommandContext context) {
            super(context, "help");
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                this.messages().factionsHelpPages().get(1).forEach(sender::sendMessage);
                return;
            }

            if(!this.checkNumber(sender, args[0])) return;

            List<String> help = this.messages().factionsHelpPages().get(Integer.parseInt(args[0]));

            if(help == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsHelpPageNotFound()
                    .replace("<page>", args[0]));
                return;
            }

            help.forEach(sender::sendMessage);
        }
    }

    public static final class ListCommand extends FactionSubCommand {

        public ListCommand(FactionsCommandContext context) {
            super(context, "list", Collections.emptyList(), null, true, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            int page = args.length == 0 ? 1
                : this.formatting().isInteger(args[0]) ? Math.max(1, Integer.parseInt(args[0])) : 1;

            Map<PlayerFaction, Integer> factions = new HashMap<>();
            PlayerFaction lazyFaction;

            for(Player online : this.server().onlinePlayers()) {
                if((lazyFaction = this.api().getPlayerFaction(online)) == null) continue;
                if(!player.canSee(online) && this.vanish().isVanished(online)) continue;

                factions.put(lazyFaction, factions.getOrDefault(lazyFaction, 0) + 1);
            }

            int pageTotal = Math.max(1, (int) Math.ceil(factions.size() / 10d));

            if(page > pageTotal) {
                sender.sendMessage(this.prefix() + this.messages().factionsListPageNotFound()
                    .replace("<number>", String.valueOf(pageTotal)));
                return;
            }

            List<Entry<PlayerFaction, Integer>> sortedFactions = new ArrayList<>(factions.entrySet());
            sortedFactions.sort(Entry.<PlayerFaction, Integer>comparingByValue().reversed());

            this.messages().factionsListHeader().forEach(line -> sender.sendMessage(line
                .replace("<page>", String.valueOf(page))
                .replace("<pageTotal>", String.valueOf(pageTotal))));

            for(int i = (page - 1) * 10; i < (page - 1) * 10 + 10; i++) {
                if(factions.size() <= i) break;

                Entry<PlayerFaction, Integer> entry = sortedFactions.get(i);

                ComponentBuilder message = new ComponentBuilder(this.messages().factionsListFactionFormat()
                    .replace("<number>", String.valueOf(i + 1))
                    .replace("<name>", entry.getKey().getName(sender))
                    .replace("<online-count>", String.valueOf(entry.getValue()))
                    .replace("<faction-size>", String.valueOf(entry.getKey().getMembers().size()))
                    .replace("<dtr>", entry.getKey().getDtrString())
                    .replace("<maxDtr>", entry.getKey().getMaxDtrString()));

                String hoverText = this.messages().factionsShowHoverText()
                    .replace("<faction>", entry.getKey().getName());

                message.event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(hoverText).create()))
                    .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                        "/f show " + entry.getKey().getName()));

                this.server().sendComponent(player, message.create());
            }

            this.messages().factionsListFooter().forEach(sender::sendMessage);
        }
    }

    public static final class ShowCommand extends FactionSubCommand {

        public ShowCommand(FactionsCommandContext context) {
            super(context, "show", Arrays.asList("who", "i", "info"), null, false, true);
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

                faction.showInformation(player);
                return;
            }

            Faction faction = this.api().getFactionByName(args[0]);
            PlayerFaction playerFaction = this.api().getPlayerFaction(args[0]);

            if(playerFaction == null && faction == null) {
                sender.sendMessage(this.prefix() + this.messages().factionsFactionDoesntExist()
                    .replace("<argument>", args[0]));
                return;
            }

            if(faction != null) faction.showInformation(sender);
            if(playerFaction != null) playerFaction.showInformation(sender);
        }
    }

    public static final class TopCommand extends FactionSubCommand {

        public TopCommand(FactionsCommandContext context) {
            super(context, "top", Collections.emptyList(), null, false, true);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length < 1) {
                sender.sendMessage(this.messages().prefix() + this.messages().leaderboardsFactionCommandUsage());
                return;
            }

            FactionsCommandsLeaderboards.Leaderboard leaderboard = this.leaderboards()
                .findFactionLeaderboard(args[0]);

            if(leaderboard == null) {
                sender.sendMessage(this.messages().prefix() + this.messages().leaderboardsTypeDoesntExist()
                    .replace("<type>", args[0]));
                return;
            }

            if(leaderboard.isEmpty()) {
                sender.sendMessage(this.messages().prefix() + this.messages().leaderboardsNoLeaderboards());
                return;
            }

            Player player = (Player) sender;
            String title = leaderboard.getTitle();
            String lineFormat = leaderboard.getLineFormat();

            int index = 1;

            sender.sendMessage(this.messages().leaderboardsCommandHeader());
            sender.sendMessage(title);

            for(FactionsCommandsLeaderboards.Entry entry : leaderboard.getEntries()) {
                Faction faction = this.api().getFactionByUuid(entry.getKey());

                String factionName = faction.getName(sender);
                String hoverText = this.messages().factionsShowHoverText().replace("<faction>", factionName);

                ComponentBuilder message = new ComponentBuilder(lineFormat
                    .replace("<number>", String.valueOf(index))
                    .replace("<faction>", factionName)
                    .replace("<value>", String.valueOf(entry.getValue())))
                    .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(hoverText).create()))
                    .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/f show " + faction.getName()));

                this.server().sendComponent(player, message.create());
                index++;
            }

            sender.sendMessage(this.messages().leaderboardsCommandFooter());
        }
    }
}
