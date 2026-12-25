package me.qiooip.lazarus.modules.dragon.bukkit.command;

import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.api.DragonFormatter;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;
import me.qiooip.lazarus.modules.dragon.api.DragonSettings;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class DragonInfoCommand extends DragonSubCommand {

    private final DragonApi api;
    private final DragonMessages messages;
    private final DragonSettings settings;
    private final DragonFormatter formatter;

    DragonInfoCommand(DragonApi api, DragonMessages messages, DragonSettings settings, DragonFormatter formatter) {
        super("info", Collections.emptyList(), null, false);
        this.api = api;
        this.messages = messages;
        this.settings = settings;
        this.formatter = formatter;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        Location dragonSpawn = this.api.getSpawnLocation();

        this.messages.infoLines().forEach(line -> sender.sendMessage(line
            .replace("<health>", String.valueOf(this.settings.health()))
            .replace("<location>", dragonSpawn == null
                ? this.messages.message(DragonMessage.ENDER_DRAGON_SPAWN_NOT_SET)
                : this.formatter.formatLocationWithWorld(dragonSpawn))));
    }
}
