package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class SpeedCommandHandler extends BaseCommandHandler {

    public SpeedCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.speed", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(args.length < 1) {
            player.sendMessage(this.message(BaseCommandMessage.SPEED_USAGE));
            return;
        }

        this.setSpeed(player, player.isFlying(), args[0]);
    }

    private void setSpeed(Player player, boolean flying, String arg) {
        if(!this.checkNumber(player, arg)) return;

        int amount = Math.abs(Integer.parseInt(arg));

        if(amount > 10) {
            player.sendMessage(this.message(BaseCommandMessage.SPEED_LIMIT_REACHED));
            return;
        }

        String type;

        if(flying) {
            player.setFlySpeed(amount * 0.1f);
            type = "fly";
        } else {
            player.setWalkSpeed(amount * 0.1f);
            type = "walk";
        }

        player.sendMessage(this.message(BaseCommandMessage.SPEED_SPEED_CHANGED,
            "<type>", type, "<value>", String.valueOf(amount)));
    }
}
