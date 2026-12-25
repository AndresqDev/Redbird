package me.qiooip.lazarus.modules.mountain.bukkit.command;

import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class MountainTimeCommand extends MountainSubCommand {

    MountainTimeCommand(MountainApi api, MountainMessages messages, String prefix) {
        super(api, messages, prefix, "time", Collections.emptyList(), "lazarus.mountain.time", false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        sender.sendMessage(this.api.nextRespawnString());
    }
}
