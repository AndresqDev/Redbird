package me.qiooip.lazarus.modules.warps.bukkit.command;

import me.qiooip.lazarus.modules.warps.api.WarpFormatter;
import me.qiooip.lazarus.modules.warps.api.WarpMessage;
import me.qiooip.lazarus.modules.warps.api.WarpMessages;
import me.qiooip.lazarus.modules.warps.api.WarpsApi;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class WarpCommandHandler extends WarpBaseCommandHandler {

    public WarpCommandHandler(WarpsApi api, WarpMessages messages, WarpFormatter formatter) {
        super(api, messages, formatter, "lazarus.warp", true);
    }

    @Override
    void executeAllowed(CommandSender sender, String[] args) {
        if(args.length == 0) {
            this.api.listWarps(sender);
            return;
        }

        Location warp = this.api.getWarp(args[0]);

        if(warp == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                WarpMessage.WARP_DOESNT_EXIST).replace("<name>", args[0]));
            return;
        }

        Player player = (Player) sender;
        if(!player.teleport(warp)) return;

        player.sendMessage(this.messages.prefix() + this.messages.message(WarpMessage.WARP_TELEPORTED)
            .replace("<name>", this.formatter.capitalize(args[0])));
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(args.length != 1 || !sender.hasPermission("lazarus.warp")) {
            return new ArrayList<>();
        }

        List<String> completions = new ArrayList<>();

        for(String warpName : this.api.getWarpNames()) {
            if(!warpName.toLowerCase().startsWith(args[0].toLowerCase())) continue;

            completions.add(warpName);
        }

        Collections.sort(completions);
        return completions;
    }
}
