package me.qiooip.lazarus.modules.conquest.bukkit.command;

import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestBroadcasts;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class ConquestStopCommand extends ConquestSubCommand {

    private final ConquestApi api;
    private final ConquestMessages messages;
    private final ConquestBroadcasts broadcasts;

    ConquestStopCommand(ConquestApi api, ConquestMessages messages, ConquestBroadcasts broadcasts) {
        super("stop", Collections.emptyList(), "lazarus.conquest.stop", false);
        this.api = api;
        this.messages = messages;
        this.broadcasts = broadcasts;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(!this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_EXCEPTION_NOT_RUNNING));
            return;
        }

        this.api.stopConquest(false);

        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_STOP_STOPPED)
            .replace("<player>", sender.getName()));
    }
}
