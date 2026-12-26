package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsProfile;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class BackCommandHandler extends BaseCommandHandler {

    public BackCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.back", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        BaseCommandsProfile profile = this.context().profiles().profile(player);

        if(profile.lastLocation() == null) {
            player.sendMessage(this.message(BaseCommandMessage.BACK_NO_LOCATION));
            return;
        }

        if(!player.teleport(profile.lastLocation())) return;
        player.sendMessage(this.message(BaseCommandMessage.BACK_TELEPORTED));
    }
}
