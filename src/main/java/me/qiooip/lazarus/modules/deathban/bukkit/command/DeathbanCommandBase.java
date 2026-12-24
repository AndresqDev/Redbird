package me.qiooip.lazarus.modules.deathban.bukkit.command;

import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessage;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessages;
import me.qiooip.lazarus.modules.deathban.api.DeathbanServer;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Objects;

abstract class DeathbanCommandBase implements CommandHandler {

    protected final DeathbanApi api;
    protected final DeathbanMessages messages;
    protected final DeathbanServer server;

    DeathbanCommandBase(DeathbanApi api, DeathbanMessages messages, DeathbanServer server) {
        this.api = Objects.requireNonNull(api, "api");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
    }

    protected boolean checkPermission(CommandSender sender, String permission) {
        if(!sender.hasPermission(permission)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.COMMANDS_NO_PERMISSION));
            return false;
        }
        return true;
    }

    protected boolean checkOfflinePlayer(CommandSender sender, OfflinePlayer offlinePlayer, String name) {
        if(!offlinePlayer.hasPlayedBefore() && !offlinePlayer.isOnline()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.COMMANDS_PLAYER_NOT_FOUND)
                .replace("<player>", name));
            return false;
        }
        return true;
    }

    protected void sendUsage(CommandSender sender, List<String> usage) {
        usage.forEach(sender::sendMessage);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
