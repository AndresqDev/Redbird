package me.qiooip.lazarus.modules.warps.bukkit.command;

import me.qiooip.lazarus.modules.warps.api.WarpFormatter;
import me.qiooip.lazarus.modules.warps.api.WarpMessage;
import me.qiooip.lazarus.modules.warps.api.WarpMessages;
import me.qiooip.lazarus.modules.warps.api.WarpsApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

abstract class WarpBaseCommandHandler implements CommandHandler {

    protected final WarpsApi api;
    protected final WarpMessages messages;
    protected final WarpFormatter formatter;
    private final String permission;
    private final boolean playerOnly;

    WarpBaseCommandHandler(WarpsApi api, WarpMessages messages, WarpFormatter formatter, String permission,
                           boolean playerOnly) {
        this.api = api;
        this.messages = messages;
        this.formatter = formatter;
        this.permission = permission;
        this.playerOnly = playerOnly;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(this.playerOnly && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                WarpMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(this.permission != null && !sender.hasPermission(this.permission)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                WarpMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        this.executeAllowed(sender, args);
        return true;
    }

    abstract void executeAllowed(CommandSender sender, String[] args);
}
