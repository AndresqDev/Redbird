package me.qiooip.lazarus.modules.hologram.bukkit.command;

import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class HologramDeleteCommand extends HologramSubCommand {

    HologramDeleteCommand(HologramApi api, HologramMessages messages) {
        super(api, messages, "delete", Collections.singletonList("remove"), "lazarus.holograms", false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.prefix + this.messages.message(HologramMessage.DELETE_USAGE));
            return;
        }

        if(!this.checkNumber(sender, args[0])) return;

        int hologramId = Integer.parseInt(args[0]);
        this.api.deleteHologram(sender, hologramId);
    }
}
