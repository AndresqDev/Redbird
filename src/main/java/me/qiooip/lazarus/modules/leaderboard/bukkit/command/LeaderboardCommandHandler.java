package me.qiooip.lazarus.modules.leaderboard.bukkit.command;

import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessage;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardSettings;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public final class LeaderboardCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.leaderboard";

    private final LeaderboardApi api;
    private final LeaderboardMessages messages;
    private final LeaderboardSettings settings;

    public LeaderboardCommandHandler(LeaderboardApi api, LeaderboardMessages messages,
                                     LeaderboardSettings settings) {
        this.api = api;
        this.messages = messages;
        this.settings = settings;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                LeaderboardMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(args.length < 1) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                LeaderboardMessage.LEADERBOARDS_COMMAND_USAGE));
            return true;
        }

        PlayerBoardType type = PlayerBoardType.getByName(args[0]);

        if(type == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                LeaderboardMessage.LEADERBOARDS_TYPE_DOESNT_EXIST).replace("<type>", args[0]));
            return true;
        }

        if(type == PlayerBoardType.KILLSTREAK && !this.settings.kitmapModeEnabled()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                LeaderboardMessage.LEADERBOARDS_KITMAP_MODE_ONLY));
            return true;
        }

        this.api.sendPlayerLeaderboard(sender, type);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        if(args.length != 1) {
            return CommandTabCompletion.completePlayers(sender, args);
        }

        List<String> completions = new ArrayList<>();

        for(PlayerBoardType type : PlayerBoardType.values()) {
            String param = type.getParamName();
            if(!param.startsWith(args[0].toUpperCase())) continue;

            completions.add(param.toLowerCase());
        }

        return completions;
    }
}
