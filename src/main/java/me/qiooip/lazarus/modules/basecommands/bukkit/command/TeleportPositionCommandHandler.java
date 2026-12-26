package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class TeleportPositionCommandHandler extends BaseCommandHandler {

    public TeleportPositionCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.teleporposition", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(args.length < 3) {
            player.sendMessage(this.message(BaseCommandMessage.TELEPORT_POSITION_USAGE));
            return;
        }

        if(!this.context().text().isInteger(args[0])
            || !this.context().text().isInteger(args[1])
            || !this.context().text().isInteger(args[2])) {
            player.sendMessage(this.message(BaseCommandMessage.COMMANDS_INVALID_NUMBER));
            return;
        }

        int x = Integer.parseInt(args[0]);
        int y = Integer.parseInt(args[1]);
        int z = Integer.parseInt(args[2]);

        if(Math.abs(x) >= 30000000 || Math.abs(z) >= 30000000) {
            player.sendMessage(this.message(BaseCommandMessage.COMMANDS_INVALID_NUMBER));
            return;
        }

        Location where = player.getLocation().clone();

        where.setX(x);
        where.setY(y);
        where.setZ(z);

        if(!player.teleport(where.add(0.5, 0, 0.5))) return;

        player.sendMessage(this.message(BaseCommandMessage.TELEPORT_POSITION_MESSAGE,
            "<x>", String.valueOf(x),
            "<y>", String.valueOf(y),
            "<z>", String.valueOf(z)));
    }
}
