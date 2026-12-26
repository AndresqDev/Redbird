package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsConfig;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsServer;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsVanish;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ListCommandHandler extends TopCommandHandler {

    private final TopCommandsConfig config;
    private final TopCommandsServer server;
    private final TopCommandsVanish vanish;

    public ListCommandHandler(
        TopCommandsMessages messages,
        TopCommandsScheduler scheduler,
        TopCommandsConfig config,
        TopCommandsServer server,
        TopCommandsVanish vanish
    ) {
        super(messages, scheduler, "lazarus.list", false, false);
        this.config = Objects.requireNonNull(config, "config");
        this.server = Objects.requireNonNull(server, "server");
        this.vanish = Objects.requireNonNull(vanish, "vanish");
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        List<String> staff = new ArrayList<>();
        TopCommandsVanish.Vanish manager = this.vanish.vanish();

        this.server.onlinePlayers().stream()
            .filter(online -> online.hasPermission("lazarus.staff"))
            .forEach(online -> {
                if(!this.config.listShowVanishedStaff() && manager.isVanished(online)) return;

                staff.add(online.getName());
            });

        String onlineStaff = staff.isEmpty()
            ? this.config.listNoStaffOnline()
            : String.join(", ", staff);
        int onlineSize = this.server.onlinePlayers().size();

        int online = this.config.listShowVanishedStaff()
            ? onlineSize
            : onlineSize - manager.vanishedAmount();

        for(String message : this.messages.listCommand()) {
            sender.sendMessage(message
                .replace("<max>", String.valueOf(this.server.maxPlayers()))
                .replace("<online>", String.valueOf(online))
                .replace("<staffonline>", onlineStaff));
        }
    }
}
