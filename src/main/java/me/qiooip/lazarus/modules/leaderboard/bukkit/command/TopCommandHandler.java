package me.qiooip.lazarus.modules.leaderboard.bukkit.command;

import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessage;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;

import java.util.List;

abstract class TopCommandHandler implements CommandHandler {

    protected final LeaderboardApi api;
    protected final LeaderboardMessages messages;
    private final String permission;

    TopCommandHandler(LeaderboardApi api, LeaderboardMessages messages, String permission) {
        this.api = api;
        this.messages = messages;
        this.permission = permission;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission(this.permission)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                LeaderboardMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        this.executeAllowed(sender, args);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(this.permission)) {
            return new java.util.ArrayList<>();
        }

        return CommandTabCompletion.completePlayers(sender, args);
    }

    abstract void executeAllowed(CommandSender sender, String[] args);
}
