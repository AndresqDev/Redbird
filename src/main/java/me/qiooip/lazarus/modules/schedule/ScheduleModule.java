package me.qiooip.lazarus.modules.schedule;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.schedule.api.ScheduleApi;
import me.qiooip.lazarus.modules.schedule.api.ScheduleEvents;
import me.qiooip.lazarus.modules.schedule.api.ScheduleLog;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;
import me.qiooip.lazarus.modules.schedule.api.ScheduleScheduler;
import me.qiooip.lazarus.modules.schedule.api.ScheduleSettings;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEvent;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEventStarter;
import me.qiooip.lazarus.modules.schedule.bukkit.ScheduleService;
import me.qiooip.lazarus.modules.schedule.bukkit.command.ScheduleCommandExecutor;
import me.qiooip.lazarus.modules.schedule.storage.ScheduleRepository;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;

import java.time.Clock;
import java.util.Collections;
import java.util.Objects;

public final class ScheduleModule implements Module, ScheduleApi {

    private final ScheduleService service;
    private final ScheduleMessages messages;
    private final ScheduleEvents events;
    private final ScheduleScheduler scheduler;
    private final ScheduledEventStarter starter;
    private final CommandRegistrar commandRegistrar;

    private ScheduleCommandExecutor command;
    private boolean listenerBound;
    private boolean active;

    public ScheduleModule(
        ScheduleRepository repository,
        ScheduleSettings settings,
        ScheduleMessages messages,
        ScheduleEvents events,
        ScheduledEventStarter starter,
        ScheduleScheduler scheduler,
        ScheduleLog log,
        Clock clock,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.events = Objects.requireNonNull(events, "events");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.starter = Objects.requireNonNull(starter, "starter");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new ScheduleService(repository, settings, messages, events, starter, scheduler, log, clock);
    }

    @Override
    public String name() {
        return "schedule";
    }

    @Override
    public void start() {
        this.service.start();
        this.events.bind(this.service::cacheNextEventSchedule);
        this.listenerBound = true;
        this.command = new ScheduleCommandExecutor(this.service, this.messages, this.scheduler, this.starter);
        this.commandRegistrar.register("schedule", Collections.emptyList(), this.command);
        this.active = true;
    }

    @Override
    public void stop() {
        try {
            if(this.active) {
                this.service.saveSchedules();
            }
        } finally {
            this.service.clearState();

            if(this.listenerBound) {
                this.events.unbind();
                this.listenerBound = false;
            }

            if(this.command != null) {
                this.command.disable();
            }

            this.active = false;
        }
    }

    @Override
    public void removeScheduleByName(String name) {
        this.service.removeScheduleByName(name);
    }

    @Override
    public ScheduledEvent getNextEventSchedule() {
        return this.service.getNextEventSchedule();
    }
}
