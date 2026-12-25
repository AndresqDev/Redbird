package me.qiooip.lazarus.modules.dragon.bukkit.command;

import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class DragonTeleportCommand extends DragonSubCommand {

    private final DragonApi api;
    private final DragonMessages messages;

    DragonTeleportCommand(DragonApi api, DragonMessages messages) {
        super("teleport", Collections.singletonList("tp"), "lazarus.enderdragon.tp", true);
        this.api = api;
        this.messages = messages;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(!this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                DragonMessage.ENDER_DRAGON_EXCEPTION_NOT_RUNNING));
            return;
        }

        Player player = (Player) sender;
        this.api.teleportToDragon(player);
    }
}
