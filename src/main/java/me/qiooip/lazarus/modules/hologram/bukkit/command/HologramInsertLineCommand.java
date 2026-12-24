package me.qiooip.lazarus.modules.hologram.bukkit.command;

import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class HologramInsertLineCommand extends HologramSubCommand {

    HologramInsertLineCommand(HologramApi api, HologramMessages messages) {
        super(api, messages, "insertline", Collections.emptyList(), "lazarus.holograms", false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length < 3) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.INSERT_LINE_USAGE));
            return;
        }

        if(!this.checkNumber(sender, args[0]) || !this.checkNumber(sender, args[1])) return;

        int hologramId = Math.abs(Integer.parseInt(args[0]));
        int lineNumber = Math.abs(Integer.parseInt(args[1]));
        String text = joinArgs(args, 3);

        this.api.insertHologramLine(sender, hologramId, lineNumber, text);
    }
}
