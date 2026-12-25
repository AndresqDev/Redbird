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

public final class ToggleSettingsCommandHandler implements CommandHandler {

    private final SettingsApi api;
    private final SettingsMessages messages;
    private final SettingsToggleOption option;
    private final String permission;

    public ToggleSettingsCommandHandler(
        SettingsApi api,
        SettingsMessages messages,
        SettingsToggleOption option,
        String permission
    ) {
        this.api = api;
        this.messages = messages;
        this.option = option;
        this.permission = permission;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                SettingsMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(this.permission != null && !sender.hasPermission(this.permission)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                SettingsMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        Player player = (Player) sender;

        switch(this.option) {
            case PUBLIC_CHAT: {
                this.api.togglePublicChat(player);
                return true;
            }
            case COBBLE: {
                this.api.toggleCobble(player);
                return true;
            }
            case DEATH_MESSAGES: {
                this.api.toggleDeathMessages(player);
                return true;
            }
            case FOUND_ORE: {
                this.api.toggleFoundOre(player);
                return true;
            }
            case LIGHTNING: {
                this.api.toggleLightning(player);
                return true;
            }
            case SCOREBOARD: {
                this.api.toggleScoreboard(player);
                return true;
            }
            default: return true;
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(this.permission != null && !sender.hasPermission(this.permission)) {
            return new ArrayList<>();
        }

        return SettingsTabCompletion.completePlayers(sender, args);
    }
}
