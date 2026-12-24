package me.qiooip.lazarus.modules.schedule.bukkit.command;

import me.qiooip.lazarus.modules.schedule.api.ScheduleMessage;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;
import me.qiooip.lazarus.modules.schedule.bukkit.ScheduleService;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class ScheduleDeleteCommand extends ScheduleSubCommand {

    ScheduleDeleteCommand(ScheduleService service, ScheduleMessages messages) {
        super(service, messages, "delete", Collections.singletonList("remove"), "lazarus.schedule.delete", false, false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.DELETE_USAGE));
            return;
        }

        if(!this.checkNumber(sender, args[0])) return;

        int scheduleId = Integer.parseInt(args[0]);
        ScheduleEntry schedule = this.service.getScheduleById(scheduleId);

        if(schedule == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.DELETE_DOESNT_EXIST)
                .replace("<id>", args[0]));
            return;
        }

        this.service.removeSchedule(schedule, true);

        sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.DELETE_DELETED)
            .replace("<id>", String.valueOf(schedule.getId())));
    }
}
