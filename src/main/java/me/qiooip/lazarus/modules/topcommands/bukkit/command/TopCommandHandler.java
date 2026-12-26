package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

abstract class TopCommandHandler implements CommandHandler {

    protected final TopCommandsMessages messages;
    private final TopCommandsScheduler scheduler;
    private final String permission;
    private final boolean forPlayersOnly;
    private final boolean executeAsync;

    TopCommandHandler(
        TopCommandsMessages messages,
        TopCommandsScheduler scheduler,
        String permission,
        boolean forPlayersOnly,
        boolean executeAsync
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.permission = permission;
        this.forPlayersOnly = forPlayersOnly;
        this.executeAsync = executeAsync;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(this.forPlayersOnly && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsForPlayersOnly());
            return true;
        }

        if(this.permission != null && !sender.hasPermission(this.permission)) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsNoPermission());
            return true;
        }

        if(this.executeAsync) {
            this.scheduler.async(() -> this.run(sender, args));
        } else {
            this.run(sender, args);
        }
        return true;
    }

    protected boolean checkConsoleSender(CommandSender sender) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsForPlayersOnly());
            return false;
        }
        return true;
    }

    protected boolean checkPlayer(CommandSender sender, Player player, String name) {
        if(player == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsPlayerNotOnline()
                .replace("<player>", name));
            return false;
        }
        return true;
    }

    protected boolean checkNumber(CommandSender sender, TopCommandsFormatter formatter, String number) {
        if(!formatter.isInteger(number)) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsInvalidNumber());
            return false;
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }

    protected abstract void run(CommandSender sender, String[] args);
}
