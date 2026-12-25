package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothBroadcasts;
import me.qiooip.lazarus.modules.koth.api.KothFormatter;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import me.qiooip.lazarus.modules.koth.api.KothScheduler;
import me.qiooip.lazarus.modules.koth.api.KothSelection;
import me.qiooip.lazarus.modules.koth.api.KothSettings;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class KothCommandExecutor implements CommandHandler {

    private final KothMessages messages;
    private final String prefix;
    private final KothScheduler scheduler;
    private final List<KothSubCommand> subCommands;

    public KothCommandExecutor(
        KothApi api,
        KothMessages messages,
        KothBroadcasts broadcasts,
        KothSettings settings,
        KothFormatter formatter,
        KothSelection selection,
        KothScheduler scheduler
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.prefix = this.messages.kothPrefix();
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.subCommands = new ArrayList<>();

        this.subCommands.add(new KothAreaCommand(api, messages, broadcasts, selection));
        this.subCommands.add(new KothCreateCommand(api, messages, settings, formatter, selection));
        this.subCommands.add(new KothDeleteCommand(api, messages));
        this.subCommands.add(new KothEndCommand(api, messages, broadcasts));
        this.subCommands.add(new KothFactionPointsCommand(api, messages, broadcasts, formatter, this.prefix));
        this.subCommands.add(new KothListCommand(api));
        this.subCommands.add(new KothLootCommand(api, messages));
        this.subCommands.add(new KothSetTimeCommand(api, messages, broadcasts, formatter));
        this.subCommands.add(new KothStartCommand(api, messages, formatter));
        this.subCommands.add(new KothStartingTimeCommand(api, messages, formatter));
        this.subCommands.add(new KothStopAllCommand(api, messages, broadcasts));
        this.subCommands.add(new KothStopCommand(api, messages, broadcasts));
        this.subCommands.add(new KothTeleportCommand(api, messages));
    }

    public void disable() {
        this.subCommands.clear();
    }

    private KothSubCommand getSubCommand(String name) {
        for(KothSubCommand sub : this.subCommands) {
            if(sub.getName().equalsIgnoreCase(name) || sub.getAliases().contains(name.toLowerCase())) {
                return sub;
            }
        }
        return null;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(args.length == 0) {
            List<String> usage = sender.hasPermission("lazarus.koth.admin")
                ? this.messages.adminUsage() : this.messages.playerUsage();
            usage.forEach(sender::sendMessage);
            return true;
        }

        KothSubCommand sub = this.getSubCommand(args[0]);

        if(sub == null) {
            sender.sendMessage(this.prefix + this.messages.message(KothMessage.COMMANDS_COMMAND_NOT_FOUND)
                .replace("<command>", args[0]));
            return true;
        }

        if(sub.isForPlayersOnly() && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.prefix + this.messages.message(KothMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(sub.getPermission() != null && !sender.hasPermission(sub.getPermission())) {
            sender.sendMessage(this.prefix + this.messages.message(KothMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(sub.isExecuteAsync()) {
            this.scheduler.runAsync(() -> sub.execute(sender, Arrays.copyOfRange(args, 1, args.length)));
        } else {
            sub.execute(sender, Arrays.copyOfRange(args, 1, args.length));
        }

        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(args.length != 1) {
            return null;
        }

        List<String> completions = new ArrayList<>();

        for(KothSubCommand subCommand : this.subCommands) {
            if(!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
