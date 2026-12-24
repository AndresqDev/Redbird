package me.qiooip.lazarus.modules.schedule.bukkit.command;

import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;
import me.qiooip.lazarus.modules.schedule.bukkit.ScheduleService;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class ScheduleClearCommand extends ScheduleSubCommand {

    ScheduleClearCommand(ScheduleService service, ScheduleMessages messages) {
        super(service, messages, "clear", Collections.emptyList(), "lazarus.schedule.clear", false, false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        this.service.clearSchedule(sender);
    }
}
