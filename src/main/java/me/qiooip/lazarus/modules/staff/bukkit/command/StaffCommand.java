package me.qiooip.lazarus.modules.staff.bukkit.command;

import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import me.qiooip.lazarus.modules.staff.api.StaffMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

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
            sender.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(this.permission != null && !sender.hasPermission(this.permission)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        this.run(sender, args);
        return true;
    }

    protected boolean checkConsoleSender(CommandSender sender) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return false;
        }
        return true;
    }

    protected boolean checkPlayer(CommandSender sender, Player player, String name) {
        if(player == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.COMMANDS_PLAYER_NOT_ONLINE)
                .replace("<player>", name));
            return false;
        }
        return true;
    }

    protected boolean checkPermission(CommandSender sender, String permission) {
        if(!sender.hasPermission(permission)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.COMMANDS_NO_PERMISSION));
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
