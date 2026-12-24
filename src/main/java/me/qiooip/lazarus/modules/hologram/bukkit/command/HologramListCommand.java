package me.qiooip.lazarus.modules.hologram.bukkit.command;

import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class HologramListCommand extends HologramSubCommand {

    HologramListCommand(HologramApi api, HologramMessages messages) {
        super(api, messages, "list", Collections.emptyList(), "lazarus.holograms", false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        this.api.listAllHolograms(sender);
    }
}
