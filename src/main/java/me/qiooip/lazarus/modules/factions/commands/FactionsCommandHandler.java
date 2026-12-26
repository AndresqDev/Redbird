package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FactionsCommandHandler implements CommandHandler {

    private final FactionsCommandContext context;
    private final List<FactionSubCommand> subCommands;

    public FactionsCommandHandler(FactionsCommandContext context) {
        this.context = context;
        this.subCommands = new ArrayList<>();
        this.registerCommands();
    }

    private void registerCommands() {
        this.registerAll(FactionsCommandRegistry.createCommands(this.context));
    }

    private void registerAll(List<FactionSubCommand> commands) {
        for(FactionSubCommand command : commands) {
            if(this.context.settings().disabledFactionSubcommands().contains(command.getName())) continue;
            this.subCommands.add(command);
        }
    }

    public FactionSubCommand getSubCommand(String name) {
        for(FactionSubCommand subCommand : this.subCommands) {
            if(subCommand.getName().equalsIgnoreCase(name)
                || subCommand.getAliases().contains(name.toLowerCase())) {
                return subCommand;
            }
        }
        return null;
    }

    public void disable() {
        this.subCommands.clear();
    }

    public List<FactionSubCommand> subCommands() {
        return this.subCommands;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        FactionsCommandsMessages messages = this.context.messages();
        String prefix = messages.factionPrefix();

        if(args.length == 0) {
            messages.factionsHelpPages().get(1).forEach(sender::sendMessage);
            return true;
        }

        FactionSubCommand subCommand = this.getSubCommand(args[0]);

        if(subCommand == null) {
            sender.sendMessage(prefix + messages.commandsCommandNotFound().replace("<command>", args[0]));
            return true;
        }

        if(subCommand.isForPlayersOnly() && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(prefix + messages.commandsForPlayersOnly());
            return true;
        }

        if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) {
            sender.sendMessage(prefix + messages.commandsNoPermission());
            return true;
        }

        String[] subArgs = Arrays.copyOfRange(args, 1, args.length);

        if(subCommand.isExecuteAsync()) {
            this.context.async().async(() -> subCommand.execute(sender, subArgs));
        } else {
            subCommand.execute(sender, subArgs);
        }

        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(args.length != 1) {
            return null;
        }

        List<String> completions = new ArrayList<>();

        for(FactionSubCommand subCommand : this.subCommands) {
            if(!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
