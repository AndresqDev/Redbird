package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import org.bukkit.command.CommandSender;

public final class HelpCommandHandler extends TopCommandHandler {

    public HelpCommandHandler(TopCommandsMessages messages, TopCommandsScheduler scheduler) {
        super(messages, scheduler, "lazarus.help", false, false);
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        for(String line : this.messages.helpMessage()) {
            sender.sendMessage(line);
        }
    }
}
