package me.qiooip.lazarus.modules.schedule.bukkit;

import me.qiooip.lazarus.modules.schedule.api.ScheduleEvents;
import me.qiooip.lazarus.modules.schedule.api.ScheduleLog;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessage;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;
import me.qiooip.lazarus.modules.schedule.api.ScheduleScheduler;
import me.qiooip.lazarus.modules.schedule.api.ScheduleSettings;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEvent;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEventStarter;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleCalendar;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleText;
import me.qiooip.lazarus.modules.schedule.storage.ScheduleRepository;
import org.bukkit.command.CommandSender;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class ScheduleService {

    private final ScheduleRepository repository;
    private final ScheduleSettings settings;
    private final ScheduleMessages messages;
    private final ScheduleEvents events;
    private final ScheduledEventStarter starter;
    private final ScheduleScheduler scheduler;
    private final ScheduleLog log;
    private final Clock clock;

    private final List<ScheduleEntry> schedules;
    private final Set<DayOfWeek> days;
    private final DateTimeFormatter timeFormatter;

    private ScheduleTask task;
    private ScheduledEvent nextEventSchedule;

    public ScheduleService(
        ScheduleRepository repository,
        ScheduleSettings settings,
        ScheduleMessages messages,
        ScheduleEvents events,
        ScheduledEventStarter starter,
        ScheduleScheduler scheduler,
        ScheduleLog log,
        Clock clock
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.events = Objects.requireNonNull(events, "events");
        this.starter = Objects.requireNonNull(starter, "starter");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.log = Objects.requireNonNull(log, "log");
        this.clock = Objects.requireNonNull(clock, "clock");

        this.schedules = new ArrayList<>();
        this.days = EnumSet.allOf(DayOfWeek.class);
        this.timeFormatter = DateTimeFormatter.ofPattern("EEEE, " + settings.dateFormat(), Locale.ENGLISH);
    }

    public void start() {
        this.schedules.clear();
        this.schedules.addAll(this.repository.load());
        if(this.days.isEmpty()) {
            this.days.addAll(EnumSet.allOf(DayOfWeek.class));
        }
        this.cacheNextEventSchedule();

        if(!this.schedules.isEmpty()) {
            this.startScheduleTask();
        }
    }

    public void saveSchedules() {
        if(this.schedules == null) return;

        this.repository.save(this.schedules);
    }

    public void clearState() {
        if(this.schedules != null) {
            this.schedules.clear();
        }
        this.days.clear();

        if(this.task != null) {
            this.cancelScheduleTask();
        }
    }

    private void startScheduleTask() {
        this.task = new ScheduleTask(this, this.settings, this.scheduler, this.starter, this.log, this.clock);
    }

    private void cancelScheduleTask() {
        this.task.cancel();
        this.task = null;
    }

    public void cacheNextEventSchedule() {
        LocalDateTime current = this.calculateScheduleOffsets();
        ScheduleEntry nextEventSchedule = this.schedules.isEmpty() ? null : this.schedules.get(0);

        if(nextEventSchedule == null) {
            this.nextEventSchedule = null;
            return;
        }

        long untilNextEvent = current.until(nextEventSchedule.getTime(), ChronoUnit.MILLIS);
        this.nextEventSchedule = new ScheduledEvent(nextEventSchedule.getName(), untilNextEvent + this.clock.millis());
    }

    public int createSchedule(String name, DayOfWeek day, String time) {
        int id = this.schedules.size() + 1;
        ScheduleEntry schedule = ScheduleCalendar.createEntry(id, name, time, day, this.now());

        if(this.task == null) {
            this.startScheduleTask();
        }

        this.schedules.add(schedule);
        this.schedules.sort(Comparator.comparing(ScheduleEntry::getTime));

        if(this.task.getDay() == day) {
            this.task.getDaySchedules().add(schedule);
        }

        this.events.fireCreate(schedule);
        return id;
    }

    public void removeSchedule(ScheduleEntry schedule, boolean save) {
        this.schedules.remove(schedule);
        this.schedules.stream().filter(s -> s.getId() > schedule.getId()).forEach(s -> s.setId(s.getId() - 1));

        if(this.task.getDay() == schedule.getTime().getDayOfWeek()) {
            this.task.getDaySchedules().remove(schedule);
        }

        if(save) {
            this.saveSchedules();
        }

        if(this.schedules.isEmpty()) {
            this.cancelScheduleTask();
        }

        this.events.fireDelete(schedule);
    }

    public void removeScheduleByName(String name) {
        List<ScheduleEntry> schedules = new ArrayList<>(this.schedules);

        for(ScheduleEntry schedule : schedules) {
            if(schedule.getName().equals(name)) {
                this.removeSchedule(schedule, false);
            }
        }

        this.saveSchedules();
    }

    public ScheduleEntry getScheduleById(int id) {
        return this.schedules.stream().filter(schedule -> schedule.getId() == id).findFirst().orElse(null);
    }

    public List<ScheduleEntry> getSchedulesByDay(DayOfWeek day) {
        return ScheduleCalendar.byDay(this.schedules, day);
    }

    private LocalDateTime calculateScheduleOffsets() {
        LocalDateTime current = this.now();
        ScheduleCalendar.advancePastAndSort(this.schedules, current);
        return current;
    }

    public void clearSchedule(CommandSender sender) {
        if(this.schedules.isEmpty()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.CLEAR_NO_SCHEDULES));
            return;
        }

        this.schedules.clear();
        this.saveSchedules();

        this.task.cancel();
        this.task = null;

        this.events.fireClear();

        this.messages.broadcast(this.messages.prefix() + this.messages.message(ScheduleMessage.CLEAR_CLEARED)
            .replace("<player>", sender.getName()), "lazarus.staff");
    }

    public void listNextSchedules(CommandSender sender) {
        if(this.schedules.isEmpty()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.LIST_NO_SCHEDULES));
            return;
        }

        LocalDateTime current = this.calculateScheduleOffsets();

        sender.sendMessage(this.messages.message(ScheduleMessage.COMMAND_HEADER));

        for(int i = 0; i < Math.min(this.settings.scheduleListEventAmount(), this.schedules.size()); i++) {
            ScheduleEntry schedule = this.schedules.get(i);

            sender.sendMessage(this.messages.message(ScheduleMessage.UPCOMING_EVENTS_FORMAT)
                .replace("<id>", String.valueOf(i + 1))
                .replace("<event>", schedule.getName())
                .replace("<time>", ScheduleText.formatMillis(current.until(schedule.getTime(), ChronoUnit.MILLIS))));
        }

        sender.sendMessage(this.messages.message(ScheduleMessage.COMMAND_FOOTER));
    }

    public void listAllSchedules(CommandSender sender) {
        if(this.schedules.isEmpty()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ScheduleMessage.LIST_NO_SCHEDULES));
            return;
        }

        sender.sendMessage(this.messages.message(ScheduleMessage.COMMAND_HEADER));
        sender.sendMessage(this.messages.message(ScheduleMessage.LIST_TITLE));
        sender.sendMessage("");
        sender.sendMessage(this.messages.message(ScheduleMessage.LIST_CURRENT_TIME)
            + this.now().format(this.timeFormatter));
        sender.sendMessage("");

        String message = sender.hasPermission("lazarus.schedule.admin")
            ? this.messages.message(ScheduleMessage.LIST_ADMIN_FORMAT)
            : this.messages.message(ScheduleMessage.LIST_PLAYER_FORMAT);

        this.days.forEach(day -> {
            List<ScheduleEntry> daySchedules = this.schedules.stream()
                .filter(schedule -> schedule.getTime().getDayOfWeek() == day).collect(Collectors.toList());

            if(daySchedules.isEmpty()) return;

            sender.sendMessage(this.messages.message(ScheduleMessage.LIST_DAY_FORMAT)
                .replace("<day>", day.getDisplayName(TextStyle.FULL, Locale.ENGLISH)));

            daySchedules.forEach(schedule -> sender.sendMessage(message
                .replace("<id>", String.valueOf(schedule.getId()))
                .replace("<event>", schedule.getName())
                .replace("<time>", schedule.getTimeString())));

            sender.sendMessage("");
        });

        sender.sendMessage(this.messages.message(ScheduleMessage.COMMAND_FOOTER));
    }

    public ScheduleTask getTask() {
        return this.task;
    }

    public ScheduledEvent getNextEventSchedule() {
        return this.nextEventSchedule;
    }

    private LocalDateTime now() {
        return ScheduleCalendar.now(this.clock, this.settings.zoneId());
    }
}
