package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class TopCommandHandler extends BaseCommandHandler {

    public TopCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.top", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        Location location = player.getWorld()
            .getHighestBlockAt(player.getLocation()).getLocation().add(0.5, 0, 0.5);
        location.setPitch(player.getLocation().getPitch());
        location.setYaw(player.getLocation().getYaw());

        if(player.teleport(location)) {
            player.sendMessage(this.message(BaseCommandMessage.TOP_COMMAND_MESSAGE));
        }
    }
}
