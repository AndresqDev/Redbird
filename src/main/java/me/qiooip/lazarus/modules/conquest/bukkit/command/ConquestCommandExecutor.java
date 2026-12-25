package me.qiooip.lazarus.modules.conquest.bukkit.command;

import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestBroadcasts;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactions;
import me.qiooip.lazarus.modules.conquest.api.ConquestFormatter;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelection;
import me.qiooip.lazarus.modules.conquest.api.ConquestSettings;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class ConquestCommandExecutor implements CommandHandler {

    private final ConquestMessages messages;
    private final String prefix;
    private final List<ConquestSubCommand> subCommands;

    public ConquestCommandExecutor(
        ConquestApi api,
        ConquestMessages messages,
        ConquestBroadcasts broadcasts,
        ConquestSettings settings,
        ConquestFormatter formatter,
        ConquestFactions factions,
        ConquestSelection selection,
        Supplier<LootApi> lootApi
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.prefix = this.messages.prefix();
        this.subCommands = new ArrayList<>();

        this.subCommands.add(new ConquestAreaCommand(messages, broadcasts, selection));
        this.subCommands.add(new ConquestInfoCommand(api, messages, formatter));
        this.subCommands.add(new ConquestLootCommand(lootApi));
        this.subCommands.add(new ConquestSetCapzoneCommand(api, messages, selection));
        this.subCommands.add(new ConquestSetPointsCommand(api, messages, factions, formatter, settings, this.prefix));
        this.subCommands.add(new ConquestStartCommand(api, messages));
        this.subCommands.add(new ConquestStopCommand(api, messages, broadcasts));
        this.subCommands.add(new ConquestTeleportCommand(api, messages));
    }

    public void disable() {
        this.subCommands.clear();
    }

    private ConquestSubCommand getSubCommand(String name) {
        for(ConquestSubCommand sub : this.subCommands) {
            if(sub.getName().equalsIgnoreCase(name) || sub.getAliases().contains(name.toLowerCase())) {
                return sub;
            }
        }
        return null;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(args.length == 0) {
            List<String> usage = sender.hasPermission("lazarus.conquest.admin")
                ? this.messages.adminUsage() : this.messages.playerUsage();
            usage.forEach(sender::sendMessage);
            return true;
        }

        ConquestSubCommand sub = this.getSubCommand(args[0]);

        if(sub == null) {
            sender.sendMessage(this.prefix + this.messages.message(ConquestMessage.COMMANDS_COMMAND_NOT_FOUND)
                .replace("<command>", args[0]));
            return true;
        }

        if(sub.isForPlayersOnly() && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.prefix + this.messages.message(ConquestMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(sub.getPermission() != null && !sender.hasPermission(sub.getPermission())) {
            sender.sendMessage(this.prefix + this.messages.message(ConquestMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        sub.execute(sender, Arrays.copyOfRange(args, 1, args.length));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(args.length != 1) {
            return null;
        }

        List<String> completions = new ArrayList<>();

        for(ConquestSubCommand subCommand : this.subCommands) {
            if(!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
