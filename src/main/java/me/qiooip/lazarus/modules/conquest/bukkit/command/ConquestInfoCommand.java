package me.qiooip.lazarus.modules.conquest.bukkit.command;

import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestFormatter;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.Objects;

final class ConquestInfoCommand extends ConquestSubCommand {

    private final ConquestApi api;
    private final ConquestMessages messages;
    private final ConquestFormatter formatter;

    ConquestInfoCommand(ConquestApi api, ConquestMessages messages, ConquestFormatter formatter) {
        super("info", Collections.emptyList(), null, false);
        this.api = api;
        this.messages = messages;
        this.formatter = formatter;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        ConquestData conquest = this.api.getConquest();

        if(conquest.getCuboids().values().stream().anyMatch(Objects::isNull)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_INFO_NOT_SETUP));
            return;
        }

        this.messages.infoLines().forEach(line -> sender.sendMessage(
            this.formatter.formatConquest(conquest, line)));
    }
}
