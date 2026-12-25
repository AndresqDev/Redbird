package me.qiooip.lazarus.modules.dragon.bukkit.command;

import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.api.DragonFormatter;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class DragonSetSpawnCommand extends DragonSubCommand {

    private final DragonApi api;
    private final DragonMessages messages;
    private final DragonFormatter formatter;

    DragonSetSpawnCommand(DragonApi api, DragonMessages messages, DragonFormatter formatter) {
        super("setspawn", Collections.emptyList(), "lazarus.enderdragon.setspawn", true);
        this.api = api;
        this.messages = messages;
        this.formatter = formatter;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(player.getWorld().getEnvironment() != World.Environment.THE_END) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                DragonMessage.ENDER_DRAGON_SET_SPAWN_NOT_IN_END));
            return;
        }

        this.api.setSpawnLocation(player);

        player.sendMessage(this.messages.prefix() + this.messages.message(DragonMessage.ENDER_DRAGON_SET_SPAWN_SET)
            .replace("<location>", this.formatter.formatLocation(player.getLocation())));
    }
}
