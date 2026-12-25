package me.qiooip.lazarus.modules.dragon.bukkit.command;

import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.api.DragonBroadcasts;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class DragonStopCommand extends DragonSubCommand {

    private final DragonApi api;
    private final DragonMessages messages;
    private final DragonBroadcasts broadcasts;

    DragonStopCommand(DragonApi api, DragonMessages messages, DragonBroadcasts broadcasts) {
        super("stop", Collections.emptyList(), "lazarus.enderdragon.stop", false);
        this.api = api;
        this.messages = messages;
        this.broadcasts = broadcasts;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(!this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                DragonMessage.ENDER_DRAGON_EXCEPTION_NOT_RUNNING));
            return;
        }

        this.api.stopEnderDragon(true);

        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(
            DragonMessage.ENDER_DRAGON_STOP_STOPPED));
    }
}
