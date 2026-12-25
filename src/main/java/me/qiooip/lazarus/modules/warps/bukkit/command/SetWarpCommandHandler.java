package me.qiooip.lazarus.modules.warps.bukkit.command;

import me.qiooip.lazarus.modules.warps.api.WarpFormatter;
import me.qiooip.lazarus.modules.warps.api.WarpMessage;
import me.qiooip.lazarus.modules.warps.api.WarpMessages;
import me.qiooip.lazarus.modules.warps.api.WarpsApi;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class SetWarpCommandHandler extends WarpBaseCommandHandler {

    public SetWarpCommandHandler(WarpsApi api, WarpMessages messages, WarpFormatter formatter) {
        super(api, messages, formatter, "lazarus.setwarp", true);
    }

    @Override
    void executeAllowed(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(WarpMessage.SET_WARP_USAGE));
            return;
        }

        Player player = (Player) sender;

        if(!this.api.addWarp(args[0], player.getLocation())) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                WarpMessage.SET_WARP_ALREADY_EXIST).replace("<name>", args[0]));
            return;
        }

        String worldName = this.formatter.formatWorld(player.getWorld());
        int x = player.getLocation().getBlockX();
        int y = player.getLocation().getBlockY();
        int z = player.getLocation().getBlockZ();

        player.sendMessage(this.messages.prefix() + this.messages.message(WarpMessage.SET_WARP_CREATED)
            .replace("<name>", args[0])
            .replace("<world>", worldName)
            .replace("<x>", String.valueOf(x))
            .replace("<y>", String.valueOf(y))
            .replace("<z>", String.valueOf(z)));
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission("lazarus.setwarp")) {
            return new ArrayList<>();
        }

        return WarpsTabCompletion.completePlayers(sender, args);
    }
}
