package me.qiooip.lazarus.modules.conquest.bukkit.command;

import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.conquest.ZoneType;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class ConquestTeleportCommand extends ConquestSubCommand {

    private final ConquestApi api;
    private final ConquestMessages messages;

    ConquestTeleportCommand(ConquestApi api, ConquestMessages messages) {
        super("teleport", Collections.singletonList("tp"), "lazarus.conquest.teleport", true);
        this.api = api;
        this.messages = messages;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_TELEPORT_USAGE));
            return;
        }

        ZoneType type;

        try {
            type = ZoneType.valueOf(args[0].toUpperCase());
        } catch(IllegalArgumentException error) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_EXCEPTION_INVALID_ZONE));
            return;
        }

        Cuboid cuboid = this.api.getConquest().getCuboid(type);

        if(cuboid == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_TELEPORT_ZONE_NOT_SET)
                .replace("<zone>", type.getName()));
            return;
        }

        ((Player) sender).teleport(cuboid.getCenter());
    }
}
