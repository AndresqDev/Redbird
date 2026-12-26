package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class WorldCommandHandler extends BaseCommandHandler {

    public WorldCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.world", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(args.length == 0) {
            player.sendMessage(this.message(BaseCommandMessage.WORLD_COMMAND_USAGE));
            return;
        }

        if(this.context().text().isInteger(args[0])) {
            int worldId = Math.abs(Integer.parseInt(args[0]));

            if(worldId > this.context().server().worlds().size() - 1) {
                player.sendMessage(this.message(BaseCommandMessage.WORLD_DOESNT_EXIST,
                    "<name>", args[0]));
                return;
            }

            Location location = player.getLocation().clone();
            location.setWorld(this.context().server().worlds().get(worldId));
            player.teleport(location);
            return;
        }

        World world = this.context().server().world(args[0]);

        if(world == null) {
            player.sendMessage(this.message(BaseCommandMessage.WORLD_DOESNT_EXIST,
                "<name>", args[0]));
            return;
        }

        Location location = player.getLocation().clone();
        location.setWorld(world);
        player.teleport(location);
    }
}
