package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.games.schedule.ScheduleData;
import me.qiooip.lazarus.games.schedule.event.ScheduleClearEvent;
import me.qiooip.lazarus.games.schedule.event.ScheduleCreateEvent;
import me.qiooip.lazarus.games.schedule.event.ScheduleDeleteEvent;
import me.qiooip.lazarus.modules.schedule.api.ScheduleEvents;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public final class LegacyScheduleEvents implements ScheduleEvents, Listener {

    private final ListenerRegistrar listenerRegistrar;
    private Runnable onScheduleChange;

    public LegacyScheduleEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = listenerRegistrar;
    }

    @Override
    public void bind(Runnable onScheduleChange) {
        this.onScheduleChange = onScheduleChange;
        this.listenerRegistrar.register(this);
    }

    @Override
    public void unbind() {
        this.listenerRegistrar.unregister(this);
        this.onScheduleChange = null;
    }

    @Override
    public void fireCreate(ScheduleEntry entry) {
        new ScheduleCreateEvent(toLegacy(entry));
    }

    @Override
    public void fireDelete(ScheduleEntry entry) {
        new ScheduleDeleteEvent(toLegacy(entry));
    }

    @Override
    public void fireClear() {
        new ScheduleClearEvent();
    }

    @EventHandler
    public void onScheduleCreate(ScheduleCreateEvent event) {
        this.notifyChange();
    }

    @EventHandler
    public void onScheduleDelete(ScheduleDeleteEvent event) {
        this.notifyChange();
    }

    @EventHandler
    public void onScheduleClear(ScheduleClearEvent event) {
        this.notifyChange();
    }

    private void notifyChange() {
        if(this.onScheduleChange != null) {
            this.onScheduleChange.run();
        }
    }

    private static ScheduleData toLegacy(ScheduleEntry entry) {
        ScheduleData schedule = new ScheduleData();
        schedule.setId(entry.getId());
        schedule.setName(entry.getName());
        schedule.setTimeString(entry.getTimeString());
        schedule.setTime(entry.getTime());
        return schedule;
    }
}
