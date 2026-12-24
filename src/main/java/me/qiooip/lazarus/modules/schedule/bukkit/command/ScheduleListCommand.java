package me.qiooip.lazarus.modules.schedule.bukkit.command;

import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;
import me.qiooip.lazarus.modules.schedule.bukkit.ScheduleService;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class ScheduleListCommand extends ScheduleSubCommand {

    ScheduleListCommand(ScheduleService service, ScheduleMessages messages) {
        super(service, messages, "list", Collections.emptyList(), null, false, true);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        this.service.listAllSchedules(sender);
    }
}
