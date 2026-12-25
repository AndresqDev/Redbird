package me.qiooip.lazarus.modules.logout.bukkit.command;

import me.qiooip.lazarus.modules.logout.api.LogoutApi;
import me.qiooip.lazarus.modules.logout.api.LogoutMessage;
import me.qiooip.lazarus.modules.logout.api.LogoutMessages;
import me.qiooip.lazarus.modules.logout.api.LogoutServer;
import me.qiooip.lazarus.modules.logout.api.LogoutSettings;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LogoutCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.logout";

    private final LogoutApi api;
    private final LogoutMessages messages;
    private final LogoutSettings settings;
    private final LogoutServer server;

    public LogoutCommandHandler(
        LogoutApi api,
        LogoutMessages messages,
        LogoutSettings settings,
        LogoutServer server
    ) {
        this.api = api;
        this.messages = messages;
        this.settings = settings;
        this.server = server;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                LogoutMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                LogoutMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        Player player = (Player) sender;

        if(this.api.isActive(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                LogoutMessage.LOGOUT_ALREADY_RUNNING));
            return true;
        }

        this.api.activate(player);
        player.sendMessage(this.messages.prefix() + this.messages.message(
            LogoutMessage.LOGOUT_START_MESSAGE).replace("<seconds>", String.valueOf(this.settings.delay())));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return LogoutTabCompletion.completePlayers(sender, args, this.server.getOnlinePlayers());
    }
}
