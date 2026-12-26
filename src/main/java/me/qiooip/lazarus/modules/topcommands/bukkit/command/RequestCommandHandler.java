package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsBroadcasts;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsConfig;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsCooldowns;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class RequestCommandHandler extends TopCommandHandler {

    private final TopCommandsCooldowns cooldowns;
    private final TopCommandsConfig config;
    private final TopCommandsFormatter formatter;
    private final TopCommandsBroadcasts broadcasts;

    public RequestCommandHandler(
        TopCommandsMessages messages,
        TopCommandsScheduler scheduler,
        TopCommandsCooldowns cooldowns,
        TopCommandsConfig config,
        TopCommandsFormatter formatter,
        TopCommandsBroadcasts broadcasts
    ) {
        super(messages, scheduler, "lazarus.request", true, false);
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
        this.config = Objects.requireNonNull(config, "config");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.requestUsage());
            return;
        }

        Player player = (Player) sender;
        TopCommandsCooldowns.Cooldown timer = this.cooldowns.cooldown();

        if(timer.isActive(player, "REQUEST")) {
            player.sendMessage(this.messages.prefix() + this.messages.requestCooldown()
                .replace("<seconds>", timer.timeLeft(player, "REQUEST")));
            return;
        }

        String message = this.formatter.joinArray(args, " ", 1);

        for(String line : this.messages.requestFormat()) {
            this.broadcasts.sendMessage(line
                .replace("<player>", player.getName())
                .replace("<message>", message), "lazarus.request.receive");
        }

        player.sendMessage(this.messages.prefix() + this.messages.requestRequested());

        timer.activate(player, "REQUEST", this.config.requestCooldown(),
            this.messages.prefix() + this.messages.requestCooldownExpired());
    }
}
