package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import org.bukkit.Statistic;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class PlaytimeCommandHandler extends StaffCommand {

    private final StaffServer server;
    private final StaffFormatting formatting;

    public PlaytimeCommandHandler(
        StaffMessages messages,
        StaffServer server,
        StaffFormatting formatting
    ) {
        super(messages, "lazarus.playtime", false);
        this.server = Objects.requireNonNull(server, "server");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.playtimeUsage());
            return;
        }

        Player target = this.server.getPlayer(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        long playTime = target.getStatistic(Statistic.PLAY_ONE_TICK);

        sender.sendMessage(this.messages.prefix() + this.messages.playtimeMessage()
            .replace("<time>", this.formatting.formatDurationWords(playTime * 50))
            .replace("<player>", target.getName()));
    }
}
