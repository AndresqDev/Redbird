package me.qiooip.lazarus.modules.hologram.bukkit.command;

import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class HologramAddLineCommand extends HologramSubCommand {

    HologramAddLineCommand(HologramApi api, HologramMessages messages) {
        super(api, messages, "addline", Collections.emptyList(), "lazarus.holograms", false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length < 2) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.ADD_LINE_USAGE));
            return;
        }

        if(!this.checkNumber(sender, args[0])) return;

        int hologramId = Math.abs(Integer.parseInt(args[0]));
        String text = joinArgs(args, 2);

        this.api.addHologramLine(sender, hologramId, text);
    }
}
