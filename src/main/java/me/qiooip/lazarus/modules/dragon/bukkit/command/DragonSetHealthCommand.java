package me.qiooip.lazarus.modules.dragon.bukkit.command;

import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.api.DragonBroadcasts;
import me.qiooip.lazarus.modules.dragon.api.DragonFormatter;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class DragonSetHealthCommand extends DragonSubCommand {

    private final DragonApi api;
    private final DragonMessages messages;
    private final DragonBroadcasts broadcasts;
    private final DragonFormatter formatter;
    private final String prefix;

    DragonSetHealthCommand(
        DragonApi api,
        DragonMessages messages,
        DragonBroadcasts broadcasts,
        DragonFormatter formatter,
        String prefix
    ) {
        super("sethealth", Collections.emptyList(), "lazarus.enderdragon.sethealth", false);
        this.api = api;
        this.messages = messages;
        this.broadcasts = broadcasts;
        this.formatter = formatter;
        this.prefix = prefix;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                DragonMessage.ENDER_DRAGON_SET_HEALTH_USAGE));
            return;
        }

        if(!this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                DragonMessage.ENDER_DRAGON_EXCEPTION_NOT_RUNNING));
            return;
        }

        if(!this.formatter.isInteger(args[0])) {
            sender.sendMessage(this.prefix + this.messages.message(DragonMessage.COMMANDS_INVALID_NUMBER));
            return;
        }

        int amount = Math.abs(Integer.parseInt(args[0]));
        this.api.changeDragonHealth(amount);

        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(
            DragonMessage.ENDER_DRAGON_SET_HEALTH_CHANGED).replace("<amount>", String.valueOf(amount)));
    }
}
