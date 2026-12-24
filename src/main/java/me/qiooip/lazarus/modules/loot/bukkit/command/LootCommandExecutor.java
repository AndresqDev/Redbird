package me.qiooip.lazarus.modules.loot.bukkit.command;

import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.modules.loot.api.LootMessages;
import me.qiooip.lazarus.modules.loot.bukkit.LootService;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class LootCommandExecutor implements CommandHandler {

    private final LootService service;
    private final LootMessages messages;
    private final Consumer<Runnable> asyncRunner;
    private final String prefix;
    private final List<LootSubCommand> subCommands;

    public LootCommandExecutor(LootService service, LootMessages messages, Consumer<Runnable> asyncRunner) {
        this.service = Objects.requireNonNull(service, "service");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.asyncRunner = Objects.requireNonNull(asyncRunner, "asyncRunner");
        this.prefix = this.messages.prefix();
        this.subCommands = new ArrayList<>();

        this.addSubCommand(new LootClearCommand(this.service, this.messages));
        this.addSubCommand(new LootEditCommand(this.service, this.messages));
        this.addSubCommand(new LootListCommand(this.service, this.messages));
        this.addSubCommand(new LootSetAmountCommand(this.service, this.messages));
        this.addSubCommand(new LootViewCommand(this.service, this.messages));
    }

    private void addSubCommand(LootSubCommand command) {
        command.setPrefix(this.prefix);
        this.subCommands.add(command);
    }

    public void disable() {
        this.subCommands.clear();
    }

    private LootSubCommand getSubCommand(String name) {
        for(LootSubCommand sub : this.subCommands) {
            if(sub.getName().equalsIgnoreCase(name) || sub.getAliases().contains(name.toLowerCase())) {
                return sub;
            }
        }
        return null;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(args.length == 0) {
            List<String> usage = sender.hasPermission("lazarus.loot.admin")
                ? this.messages.adminUsage()
                : this.messages.playerUsage();
            usage.forEach(sender::sendMessage);
            return true;
        }

        LootSubCommand sub = this.getSubCommand(args[0]);

        if(sub == null) {
            sender.sendMessage(this.prefix + this.messages.message(LootMessage.COMMANDS_COMMAND_NOT_FOUND)
                .replace("<command>", args[0]));
            return true;
        }

        if(sub.isForPlayersOnly() && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.prefix + this.messages.message(LootMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(sub.getPermission() != null && !sender.hasPermission(sub.getPermission())) {
            sender.sendMessage(this.prefix + this.messages.message(LootMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(sub.isExecuteAsync()) {
            this.asyncRunner.accept(() -> sub.execute(sender, Arrays.copyOfRange(args, 1, args.length)));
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

        for(LootSubCommand subCommand : this.subCommands) {
            if(!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
