package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsBroadcasts;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsConfig;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsCooldowns;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsServer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class ReportCommandHandler extends TopCommandHandler {

    private final TopCommandsServer server;
    private final TopCommandsCooldowns cooldowns;
    private final TopCommandsConfig config;
    private final TopCommandsFormatter formatter;
    private final TopCommandsBroadcasts broadcasts;

    public ReportCommandHandler(
        TopCommandsMessages messages,
        TopCommandsScheduler scheduler,
        TopCommandsServer server,
        TopCommandsCooldowns cooldowns,
        TopCommandsConfig config,
        TopCommandsFormatter formatter,
        TopCommandsBroadcasts broadcasts
    ) {
        super(messages, scheduler, "lazarus.report", true, false);
        this.server = Objects.requireNonNull(server, "server");
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
        this.config = Objects.requireNonNull(config, "config");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        if(args.length < 2) {
            sender.sendMessage(this.messages.prefix() + this.messages.reportUsage());
            return;
        }

        Player player = (Player) sender;
        Player target = this.server.player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        TopCommandsCooldowns.Cooldown timer = this.cooldowns.cooldown();

        if(timer.isActive(player, "REPORT")) {
            player.sendMessage(this.messages.prefix() + this.messages.reportCooldown()
                .replace("<seconds>", timer.timeLeft(player, "REPORT")));
            return;
        }

        String reason = this.formatter.joinArray(args, " ", 2);

        for(String line : this.messages.reportFormat()) {
            this.broadcasts.sendMessage(line
                .replace("<reporter>", player.getName())
                .replace("<suspect>", target.getName())
                .replace("<reason>", reason), "lazarus.report.receive");
        }

        player.sendMessage(this.messages.prefix() + this.messages.reportReported()
            .replace("<player>", target.getName()));

        timer.activate(player, "REPORT", this.config.reportCooldown(),
            this.messages.prefix() + this.messages.reportCooldownExpired());
    }
}
