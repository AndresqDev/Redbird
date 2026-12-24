package me.qiooip.lazarus.modules.schedule.bukkit.command;

import me.qiooip.lazarus.modules.schedule.api.ScheduleMessage;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEventStarter;
import me.qiooip.lazarus.modules.schedule.bukkit.ScheduleService;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleText;
import org.bukkit.command.CommandSender;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class ScheduleCreateCommand extends ScheduleSubCommand {

    private final ScheduledEventStarter starter;
    private final List<String> days;

    ScheduleCreateCommand(ScheduleService service, ScheduleMessages messages, ScheduledEventStarter starter) {
        super(service, messages, "create", Collections.singletonList("new"), "lazarus.schedule.create", false, false);

        this.starter = starter;
        this.days = Arrays.asList("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length < 3) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.CREATE_USAGE));
            return;
        }

        boolean kothExists = this.starter.kothExists(args[0]);

        if(!args[0].equalsIgnoreCase("Conquest") && !args[0].equalsIgnoreCase("DTC")
            && !args[0].equalsIgnoreCase("EnderDragon") && !kothExists) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.CREATE_EVENT_DOESNT_EXIST)
                .replace("<name>", args[0]));
            return;
        }

        String dayName = ScheduleText.capitalize(args[1].toLowerCase());

        if(!dayName.equalsIgnoreCase("daily") && !dayName.equalsIgnoreCase("all") && !this.days.contains(dayName)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.CREATE_INCORRECT_DAY_FORMAT));
            return;
        }

        if(!ScheduleText.isTimeValid(args[2])) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.CREATE_INCORRECT_TIME_FORMAT));
            return;
        }

        if(dayName.equalsIgnoreCase("daily") || dayName.equalsIgnoreCase("all")) {
            this.days.forEach(day -> this.createSchedule(sender, args[0], day, args[2]));
        } else {
            this.createSchedule(sender, args[0], args[1], args[2]);
        }
    }

    private void createSchedule(CommandSender sender, String name, String dayName, String time) {
        DayOfWeek day = DayOfWeek.valueOf(dayName.toUpperCase());

        int id = this.service.createSchedule(name, day, ScheduleText.normalizeTime(time));

        sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.CREATE_CREATED)
            .replace("<id>", String.valueOf(id)));
    }
}
