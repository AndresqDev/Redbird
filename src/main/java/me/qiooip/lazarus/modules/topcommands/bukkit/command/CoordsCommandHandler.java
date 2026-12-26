package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import org.bukkit.command.CommandSender;

public final class CoordsCommandHandler extends TopCommandHandler {

    public CoordsCommandHandler(TopCommandsMessages messages, TopCommandsScheduler scheduler) {
        super(messages, scheduler, "lazarus.coords", false, false);
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        for(String line : this.messages.coordsMessage()) {
            sender.sendMessage(line);
        }
    }
}
