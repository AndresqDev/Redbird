package me.qiooip.lazarus.modules.conquest.bukkit.command;

import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class ConquestStartCommand extends ConquestSubCommand {

    private final ConquestApi api;
    private final ConquestMessages messages;

    ConquestStartCommand(ConquestApi api, ConquestMessages messages) {
        super("start", Collections.emptyList(), "lazarus.conquest.start", false);
        this.api = api;
        this.messages = messages;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(this.api.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_START_ALREADY_RUNNING));
            return;
        }

        this.api.startConquest(sender);
    }
}
