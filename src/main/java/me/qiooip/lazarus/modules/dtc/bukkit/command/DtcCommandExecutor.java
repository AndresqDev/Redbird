package me.qiooip.lazarus.modules.dtc.bukkit.command;

import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcBroadcasts;
import me.qiooip.lazarus.modules.dtc.api.DtcLocationFormatter;
import me.qiooip.lazarus.modules.dtc.api.DtcLoot;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import me.qiooip.lazarus.modules.dtc.api.DtcSelection;
import me.qiooip.lazarus.modules.dtc.api.DtcSettings;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class DtcCommandExecutor implements CommandHandler {

    private final DtcMessages messages;
    private final String prefix;
    private final List<DtcSubCommand> subCommands;

    public DtcCommandExecutor(
        DtcApi api,
        DtcMessages messages,
        DtcSettings settings,
        DtcBroadcasts broadcasts,
        DtcLocationFormatter locationFormatter,
        DtcSelection selection,
        DtcLoot loot
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.prefix = this.messages.prefix();
        this.subCommands = new ArrayList<>();

        this.subCommands.add(new DtcAreaCommand(api, messages, selection, broadcasts));
        this.subCommands.add(new DtcInfoCommand(api, messages, settings, locationFormatter));
        this.subCommands.add(new DtcLootCommand(api, messages, loot));
        this.subCommands.add(new DtcSetCommand(api, messages, locationFormatter));
        this.subCommands.add(new DtcSetHealthCommand(api, messages, broadcasts));
        this.subCommands.add(new DtcStartCommand(api, messages, settings));
        this.subCommands.add(new DtcStopCommand(api, messages, broadcasts));
        this.subCommands.add(new DtcTeleportCommand(api, messages));
    }

    public void disable() {
        this.subCommands.clear();
    }

    private DtcSubCommand getSubCommand(String name) {
        for(DtcSubCommand sub : this.subCommands) {
            if(sub.getName().equalsIgnoreCase(name) || sub.getAliases().contains(name.toLowerCase())) {
                return sub;
            }
        }
        return null;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(args.length == 0) {
            List<String> usage = sender.hasPermission("lazarus.dtc.admin")
                ? this.messages.adminUsage()
                : this.messages.playerUsage();
            usage.forEach(sender::sendMessage);
            return true;
        }

        DtcSubCommand sub = this.getSubCommand(args[0]);

        if(sub == null) {
            sender.sendMessage(this.prefix + this.messages.message(DtcMessage.COMMANDS_COMMAND_NOT_FOUND)
                .replace("<command>", args[0]));
            return true;
        }

        if(sub.isForPlayersOnly() && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.prefix + this.messages.message(DtcMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(sub.getPermission() != null && !sender.hasPermission(sub.getPermission())) {
            sender.sendMessage(this.prefix + this.messages.message(DtcMessage.COMMANDS_NO_PERMISSION));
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

        for(DtcSubCommand subCommand : this.subCommands) {
            if(!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
