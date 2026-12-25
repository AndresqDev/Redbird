package me.qiooip.lazarus.modules.mountain.bukkit.command;

import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainBroadcasts;
import me.qiooip.lazarus.modules.mountain.api.MountainFormatter;
import me.qiooip.lazarus.modules.mountain.api.MountainMessage;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;
import me.qiooip.lazarus.modules.mountain.api.MountainSelection;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class MountainCommandExecutor implements CommandHandler {

    private final MountainMessages messages;
    private final String prefix;
    private final List<String> playerUsage;
    private final List<MountainSubCommand> subCommands;

    public MountainCommandExecutor(
        MountainApi api,
        MountainMessages messages,
        MountainBroadcasts broadcasts,
        MountainFormatter formatter,
        MountainSelection selection
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.prefix = this.messages.prefix();
        this.playerUsage = Collections.singletonList(api.nextRespawnString());
        this.subCommands = new ArrayList<>();

        this.subCommands.add(new MountainCreateCommand(api, messages, this.prefix, selection));
        this.subCommands.add(new MountainDeleteCommand(api, messages, this.prefix));
        this.subCommands.add(new MountainListCommand(api, messages, this.prefix));
        this.subCommands.add(new MountainRespawnCommand(api, messages, this.prefix, broadcasts, formatter));
        this.subCommands.add(new MountainTeleportCommand(api, messages, this.prefix));
        this.subCommands.add(new MountainTimeCommand(api, messages, this.prefix));
        this.subCommands.add(new MountainUpdateCommand(api, messages, this.prefix));
    }

    public void disable() {
        this.subCommands.clear();
    }

    private MountainSubCommand getSubCommand(String name) {
        for(MountainSubCommand sub : this.subCommands) {
            if(sub.getName().equalsIgnoreCase(name) || sub.getAliases().contains(name.toLowerCase())) {
                return sub;
            }
        }
        return null;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(args.length == 0) {
            List<String> usage = sender.hasPermission("lazarus.mountain.admin")
                ? this.messages.adminUsage() : this.playerUsage;
            usage.forEach(sender::sendMessage);
            return true;
        }

        MountainSubCommand sub = this.getSubCommand(args[0]);

        if(sub == null) {
            sender.sendMessage(this.prefix + this.messages.message(MountainMessage.COMMANDS_COMMAND_NOT_FOUND)
                .replace("<command>", args[0]));
            return true;
        }

        if(sub.isForPlayersOnly() && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.prefix + this.messages.message(MountainMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(sub.getPermission() != null && !sender.hasPermission(sub.getPermission())) {
            sender.sendMessage(this.prefix + this.messages.message(MountainMessage.COMMANDS_NO_PERMISSION));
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

        for(MountainSubCommand subCommand : this.subCommands) {
            if(!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
