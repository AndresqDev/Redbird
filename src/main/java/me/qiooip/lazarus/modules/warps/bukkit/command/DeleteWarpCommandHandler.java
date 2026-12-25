package me.qiooip.lazarus.modules.warps.bukkit.command;

import me.qiooip.lazarus.modules.warps.api.WarpFormatter;
import me.qiooip.lazarus.modules.warps.api.WarpMessage;
import me.qiooip.lazarus.modules.warps.api.WarpMessages;
import me.qiooip.lazarus.modules.warps.api.WarpsApi;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DeleteWarpCommandHandler extends WarpBaseCommandHandler {

    public DeleteWarpCommandHandler(WarpsApi api, WarpMessages messages, WarpFormatter formatter) {
        super(api, messages, formatter, "lazarus.delwarp", false);
    }

    @Override
    void executeAllowed(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(WarpMessage.DEL_WARP_USAGE));
            return;
        }

        if(!this.api.deleteWarp(args[0])) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                WarpMessage.DEL_WARP_DOESNT_EXIST).replace("<name>", args[0]));
            return;
        }

        sender.sendMessage(this.messages.prefix() + this.messages.message(WarpMessage.DEL_WARP_DELETED)
            .replace("<name>", args[0]));
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(args.length != 1 || !sender.hasPermission("lazarus.delwarp")) {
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
