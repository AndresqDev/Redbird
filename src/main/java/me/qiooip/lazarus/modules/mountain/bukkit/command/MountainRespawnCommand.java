package me.qiooip.lazarus.modules.mountain.bukkit.command;

import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainBroadcasts;
import me.qiooip.lazarus.modules.mountain.api.MountainFormatter;
import me.qiooip.lazarus.modules.mountain.api.MountainMessage;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class MountainRespawnCommand extends MountainSubCommand {

    private final MountainBroadcasts broadcasts;
    private final MountainFormatter formatter;

    MountainRespawnCommand(
        MountainApi api,
        MountainMessages messages,
        String prefix,
        MountainBroadcasts broadcasts,
        MountainFormatter formatter
    ) {
        super(api, messages, prefix, "respawn", Collections.emptyList(), "lazarus.mountain.respawn", false);
        this.broadcasts = broadcasts;
        this.formatter = formatter;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.RESPAWN_USAGE));
            return;
        }

        if(!this.checkNumber(sender, args[0])) return;

        MountainData mountain = this.api.getMountain(Integer.parseInt(args[0]));

        if(mountain == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.EXCEPTION_DOESNT_EXISTS)
                .replace("<id>", args[0]));
            return;
        }

        mountain.respawn();
        this.broadcasts.sendMessage(this.formatter.formatPlaceholders(mountain,
            this.messages.message(MountainMessage.RESPAWN_RESPAWNED)));
    }
}
