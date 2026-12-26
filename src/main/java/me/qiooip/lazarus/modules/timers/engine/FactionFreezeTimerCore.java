package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFaction;
import me.qiooip.lazarus.modules.timers.api.TimersFactions;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersSection;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class FactionFreezeTimerCore extends SystemTimerCore {

    private final TimersFactions factionsPort;
    private final DtrRegenTimerCore dtrRegenTimer;
    private Map<UUID, TimersTask> factions;

    public FactionFreezeTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersBroadcasts broadcasts,
        TimersSettings settings,
        TimersMessages messages,
        TimersFactions factionsPort,
        DtrRegenTimerCore dtrRegenTimer
    ) {
        super(executor, events, formatting, persistence, broadcasts, "FactionFreezeTimer",
            settings.factionDtrFreezeDurationMinutes() * 60, false);
        this.factionsPort = factionsPort;
        this.dtrRegenTimer = dtrRegenTimer;
        this.factions = new HashMap<>();
        this.expiryMessage(messages.factionsNoLongerFrozen());
    }

    @Override
    public void disable() {
        this.saveTimer();

        this.factions.values().forEach(future -> future.cancel(true));
        this.factions.clear();
    }

    @Override
    public void loadTimer() {
        this.factions = new HashMap<>();

        TimersSection section = this.persistence.file().section("FactionFreezeTimer");
        if(section == null) return;

        section.keys().forEach(key -> {
            UUID uuid = UUID.fromString(key);
            TimersFaction faction = this.factionsPort.playerFaction(uuid);

            if(faction != null) {
                this.activate(faction, (int) section.getLong(key) / 1000);
            }
        });
    }

    @Override
    public void saveTimer() {
        TimersSection section = this.persistence.file().createSection("FactionFreezeTimer");
        this.factions.forEach((uuid, future) -> section.set(uuid.toString(), future.getDelay(TimeUnit.MILLISECONDS)));
    }

    public void activate(TimersFaction playerFaction) {
        this.cancel(playerFaction.id());
        this.activate(playerFaction, this.delay());
    }

    public void activate(TimersFaction playerFaction, int delay) {
        UUID factionId = playerFaction.id();
        if(delay <= 0 || this.isActive(factionId)) return;

        this.factions.put(factionId, this.scheduleExpiry(factionId, delay));
        this.dtrRegenTimer.removeFaction(playerFaction);
    }

    public void cancel(TimersFaction playerFaction) {
        this.cancel(playerFaction.id());
    }

    public void cancel(UUID uuid) {
        if(!this.isActive(uuid)) return;
        this.factions.remove(uuid).cancel(true);
    }

    public boolean isActive(TimersFaction playerFaction) {
        return this.isActive(playerFaction.id());
    }

    public boolean isActive(UUID uuid) {
        return this.factions.containsKey(uuid);
    }

    public long getCooldown(TimersFaction playerFaction) {
        TimersTask future = this.factions.get(playerFaction.id());
        return future != null ? future.getDelay(TimeUnit.MILLISECONDS) : 0L;
    }

    private void handleUnfreeze(UUID uuid) {
        TimersFaction playerFaction = this.factionsPort.playerFaction(uuid);
        if(playerFaction == null) return;

        this.dtrRegenTimer.addFaction(playerFaction, playerFaction.dtr());

        if(this.expiryMessage() != null) {
            playerFaction.sendMessage(this.expiryMessage());
        }
    }

    private TimersTask scheduleExpiry(UUID uuid, int delay) {
        return this.executor.schedule(() -> {
            try {
                this.factions.remove(uuid);
                this.handleUnfreeze(uuid);
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }
}
