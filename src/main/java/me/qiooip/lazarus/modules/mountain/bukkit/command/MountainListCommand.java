package me.qiooip.lazarus.modules.mountain.bukkit.command;

import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class MountainListCommand extends MountainSubCommand {

    MountainListCommand(MountainApi api, MountainMessages messages, String prefix) {
        super(api, messages, prefix, "list", Collections.emptyList(), null, false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        this.api.listMountains(sender);
    }
}
