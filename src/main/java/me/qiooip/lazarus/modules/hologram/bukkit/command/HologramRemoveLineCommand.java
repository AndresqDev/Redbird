package me.qiooip.lazarus.modules.hologram.bukkit.command;

import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class HologramRemoveLineCommand extends HologramSubCommand {

    HologramRemoveLineCommand(HologramApi api, HologramMessages messages) {
        super(api, messages, "removeline", Collections.emptyList(), "lazarus.holograms", false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length < 2) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.REMOVE_LINE_USAGE));
            return;
        }

        if(!this.checkNumber(sender, args[0]) || !this.checkNumber(sender, args[1])) return;

        int hologramId = Math.abs(Integer.parseInt(args[0]));
        int lineNumber = Math.abs(Integer.parseInt(args[1]));

        this.api.removeHologramLine(sender, hologramId, lineNumber);
    }
}
