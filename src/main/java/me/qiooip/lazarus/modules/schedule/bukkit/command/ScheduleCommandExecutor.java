package me.qiooip.lazarus.modules.schedule.bukkit.command;

import me.qiooip.lazarus.modules.schedule.api.ScheduleMessage;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;
import me.qiooip.lazarus.modules.schedule.api.ScheduleScheduler;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEventStarter;
import me.qiooip.lazarus.modules.schedule.bukkit.ScheduleService;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ScheduleCommandExecutor implements CommandHandler {

    private final ScheduleService service;
    private final ScheduleMessages messages;
    private final ScheduleScheduler scheduler;
    private final List<ScheduleSubCommand> subCommands;

    public ScheduleCommandExecutor(
        ScheduleService service,
        ScheduleMessages messages,
        ScheduleScheduler scheduler,
        ScheduledEventStarter starter
    ) {
        this.service = service;
        this.messages = messages;
        this.scheduler = scheduler;
        this.subCommands = new ArrayList<>();

        this.addSubCommand(new ScheduleClearCommand(service, messages));
        this.addSubCommand(new ScheduleCreateCommand(service, messages, starter));
        this.addSubCommand(new ScheduleDeleteCommand(service, messages));
        this.addSubCommand(new ScheduleListCommand(service, messages));
        this.addSubCommand(new ScheduleNextCommand(service, messages));
    }

    private void addSubCommand(ScheduleSubCommand command) {
        command.setPrefix(null);
        this.subCommands.add(command);
    }

    public void disable() {
        this.subCommands.clear();
    }

    private ScheduleSubCommand getSubCommand(String name) {
        for(ScheduleSubCommand sub : this.subCommands) {
            if(sub.getName().equalsIgnoreCase(name) || sub.getAliases().contains(name.toLowerCase())) {
                return sub;
            }
        }
        return null;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(args.length == 0) {
            if(sender.hasPermission("lazarus.schedule.admin")) {
                this.messages.adminUsage().forEach(sender::sendMessage);
            } else {
                this.scheduler.runAsync(() -> this.service.listNextSchedules(sender));
            }
            return true;
        }

        ScheduleSubCommand sub = this.getSubCommand(args[0]);

        if(sub == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.COMMANDS_COMMAND_NOT_FOUND)
                .replace("<command>", args[0]));
            return true;
        }

        if(sub.isForPlayersOnly() && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(sub.getPermission() != null && !sender.hasPermission(sub.getPermission())) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.COMMANDS_NO_PERMISSION));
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

        for(ScheduleSubCommand subCommand : this.subCommands) {
            if(!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
