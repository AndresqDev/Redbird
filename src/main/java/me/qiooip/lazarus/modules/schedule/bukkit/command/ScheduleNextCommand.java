package me.qiooip.lazarus.modules.schedule.bukkit.command;

import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;
import me.qiooip.lazarus.modules.schedule.bukkit.ScheduleService;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class ScheduleNextCommand extends ScheduleSubCommand {

    ScheduleNextCommand(ScheduleService service, ScheduleMessages messages) {
        super(service, messages, "next", Collections.emptyList(), null, false, true);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        this.service.listNextSchedules(sender);
    }
}
