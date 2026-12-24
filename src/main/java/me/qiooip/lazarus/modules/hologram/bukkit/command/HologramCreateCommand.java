package me.qiooip.lazarus.modules.hologram.bukkit.command;

import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class HologramCreateCommand extends HologramSubCommand {

    HologramCreateCommand(HologramApi api, HologramMessages messages) {
        super(api, messages, "create", Collections.emptyList(), "lazarus.holograms", true);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length < 1) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.CREATE_USAGE));
            return;
        }

        this.api.createHologram((Player) sender, args[0]);
    }
}
