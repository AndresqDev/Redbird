package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

abstract class StaffCommand implements CommandHandler {

    protected final StaffMessages messages;
    private final String permission;
    private final boolean forPlayersOnly;

    StaffCommand(StaffMessages messages, String permission, boolean forPlayersOnly) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.permission = permission;
        this.forPlayersOnly = forPlayersOnly;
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

        this.executeCommand(sender, args);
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

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(this.permission != null && !sender.hasPermission(this.permission)) {
            return new ArrayList<>();
        }

        return this.tabCompleteCommand(sender, alias, args);
    }

    protected List<String> tabCompleteCommand(CommandSender sender, String alias, String[] args) {
        return null;
    }

    protected abstract void executeCommand(CommandSender sender, String[] args);
}
