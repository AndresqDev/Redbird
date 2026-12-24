package me.qiooip.lazarus.modules.hologram.bukkit.command;

import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class HologramTeleportHereCommand extends HologramSubCommand {

    HologramTeleportHereCommand(HologramApi api, HologramMessages messages) {
        super(api, messages, "teleporthere", Collections.singletonList("tphere"), "lazarus.holograms", true);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.prefix + this.messages.message(HologramMessage.TELEPORT_HERE_USAGE));
            return;
        }

        if(!this.checkNumber(sender, args[0])) return;

        int hologramId = Integer.parseInt(args[0]);
        this.api.teleportHologram((Player) sender, hologramId);
    }
}
