package me.qiooip.lazarus.modules.mountain.bukkit.command;

import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainMessage;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class MountainTeleportCommand extends MountainSubCommand {

    MountainTeleportCommand(MountainApi api, MountainMessages messages, String prefix) {
        super(api, messages, prefix, "teleport", Collections.singletonList("tp"), "lazarus.mountain.tp", true);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.TELEPORT_USAGE));
            return;
        }

        if(!this.checkNumber(sender, args[0])) return;

        MountainData mountain = this.api.getMountain(Integer.parseInt(args[0]));

        if(mountain == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.EXCEPTION_DOESNT_EXISTS)
                .replace("<id>", args[0]));
            return;
        }

        Player player = (Player) sender;
        player.teleport(mountain.getCuboid().getCenter());
    }
}
