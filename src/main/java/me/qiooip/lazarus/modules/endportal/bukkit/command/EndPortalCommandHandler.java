package me.qiooip.lazarus.modules.endportal.bukkit.command;

import me.qiooip.lazarus.modules.endportal.api.EndPortalApi;
import me.qiooip.lazarus.modules.endportal.api.EndPortalMessage;
import me.qiooip.lazarus.modules.endportal.api.EndPortalMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public final class EndPortalCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.endportal";

    private final EndPortalApi api;
    private final EndPortalMessages messages;

    public EndPortalCommandHandler(EndPortalApi api, EndPortalMessages messages) {
        this.api = api;
        this.messages = messages;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                EndPortalMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                EndPortalMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        Player player = (Player) sender;
        this.api.startSelection(player);
        player.sendMessage(this.messages.prefix() + this.messages.message(
            EndPortalMessage.SELECTOR_ADDED_TO_INVENTORY));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
