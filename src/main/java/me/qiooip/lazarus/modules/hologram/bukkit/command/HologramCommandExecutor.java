package me.qiooip.lazarus.modules.hologram.bukkit.command;

import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class HologramCommandExecutor implements CommandHandler {

    private final HologramApi api;
    private final HologramMessages messages;
    private final String prefix;
    private final List<String> adminUsage;
    private final List<String> playerUsage;
    private final List<HologramSubCommand> subCommands;

    public HologramCommandExecutor(HologramApi api, HologramMessages messages) {
        this.api = Objects.requireNonNull(api, "api");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.prefix = this.messages.prefix();
        this.adminUsage = this.messages.adminUsage();
        this.playerUsage = this.messages.playerUsage();
        this.subCommands = new ArrayList<>();

        this.addSubCommand(new HologramAddLineCommand(this.api, this.messages));
        this.addSubCommand(new HologramCreateCommand(this.api, this.messages));
        this.addSubCommand(new HologramDeleteCommand(this.api, this.messages));
        this.addSubCommand(new HologramInsertLineCommand(this.api, this.messages));
        this.addSubCommand(new HologramListCommand(this.api, this.messages));
        this.addSubCommand(new HologramRemoveLineCommand(this.api, this.messages));
        this.addSubCommand(new HologramTeleportCommand(this.api, this.messages));
        this.addSubCommand(new HologramTeleportHereCommand(this.api, this.messages));
        this.addSubCommand(new HologramUpdateLineCommand(this.api, this.messages));
    }

    private void addSubCommand(HologramSubCommand command) {
        command.setPrefix(this.prefix);
        this.subCommands.add(command);
    }

    public void disable() {
        this.subCommands.clear();
    }

    private HologramSubCommand getSubCommand(String name) {
        for(HologramSubCommand sub : this.subCommands) {
            if(sub.getName().equalsIgnoreCase(name) || sub.getAliases().contains(name.toLowerCase())) {
                return sub;
            }
        }
        return null;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(args.length == 0) {
            List<String> usage = sender.hasPermission("lazarus.holograms") ? this.adminUsage : this.playerUsage;
            usage.forEach(sender::sendMessage);
            return true;
        }

        HologramSubCommand sub = this.getSubCommand(args[0]);

        if(sub == null) {
            sender.sendMessage(this.prefix + this.messages.message(HologramMessage.COMMANDS_COMMAND_NOT_FOUND)
                .replace("<command>", args[0]));
            return true;
        }

        if(sub.isForPlayersOnly() && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.prefix + this.messages.message(HologramMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(sub.getPermission() != null && !sender.hasPermission(sub.getPermission())) {
            sender.sendMessage(this.prefix + this.messages.message(HologramMessage.COMMANDS_NO_PERMISSION));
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

        for(HologramSubCommand subCommand : this.subCommands) {
            if(!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
