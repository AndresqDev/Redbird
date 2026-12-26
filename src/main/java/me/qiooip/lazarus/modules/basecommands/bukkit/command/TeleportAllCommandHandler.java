package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class TeleportAllCommandHandler extends BaseCommandHandler {

    public TeleportAllCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.teleportall", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        this.context().server().onlinePlayers().stream()
            .filter(online -> online != player)
            .forEach(online -> {
                if(!online.teleport(player)) return;
                online.sendMessage(this.message(BaseCommandMessage.TELEPORT_MESSAGE,
                    "<player>", player.getName()));
            });

        player.sendMessage(this.message(BaseCommandMessage.TELEPORT_ALL_MESSAGE));
    }
}
