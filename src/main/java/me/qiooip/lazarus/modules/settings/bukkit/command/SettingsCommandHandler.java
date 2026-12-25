package me.qiooip.lazarus.modules.settings.bukkit.command;

import me.qiooip.lazarus.modules.settings.api.SettingsApi;
import me.qiooip.lazarus.modules.settings.api.SettingsMessage;
import me.qiooip.lazarus.modules.settings.api.SettingsMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class SettingsCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.settings";

    private final SettingsApi api;
    private final SettingsMessages messages;

    public SettingsCommandHandler(SettingsApi api, SettingsMessages messages) {
        this.api = api;
        this.messages = messages;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                SettingsMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                SettingsMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        Player player = (Player) sender;
        player.openInventory(this.api.getSettingsInventory(player));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return SettingsTabCompletion.completePlayers(sender, args);
    }
}
