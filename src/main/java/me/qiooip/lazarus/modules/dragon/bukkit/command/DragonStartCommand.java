package me.qiooip.lazarus.modules.dragon.bukkit.command;

import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class DragonStartCommand extends DragonSubCommand {

    private final DragonApi api;
    private final DragonMessages messages;

    DragonStartCommand(DragonApi api, DragonMessages messages) {
        super("start", Collections.emptyList(), "lazarus.enderdragon.start", false);
        this.api = api;
        this.messages = messages;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                DragonMessage.ENDER_DRAGON_START_ALREADY_RUNNING));
            return;
        }

        this.api.startEnderDragon(sender);
    }
}
