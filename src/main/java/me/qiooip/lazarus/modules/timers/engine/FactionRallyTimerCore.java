package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFaction;
import me.qiooip.lazarus.modules.timers.api.TimersFactions;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class FactionRallyTimerCore extends SystemTimerCore {

    private final TimersFactions factionsPort;
    private final Map<UUID, TimersTask> factions;

    public FactionRallyTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersBroadcasts broadcasts,
        TimersSettings settings,
        TimersMessages messages,
        TimersFactions factionsPort
    ) {
        super(executor, events, formatting, persistence, broadcasts, "FactionRallyTimer",
            settings.factionRallyExpireAfter(), false);
        this.factionsPort = factionsPort;
        this.factions = new HashMap<>();
        this.expiryMessage(messages.factionPrefix() + messages.factionsRallyExpired());
    }

    @Override
    public void disable() {
        this.factions.values().forEach(future -> future.cancel(true));
        this.factions.clear();
    }

    public void activate(TimersFaction playerFaction) {
        this.cancel(playerFaction.id());
        this.activate(playerFaction.id());
    }

    public void activate(UUID uuid) {
        if(this.delay() <= 0 || this.isActive(uuid)) return;
        this.factions.put(uuid, this.scheduleExpiry(uuid, this.delay()));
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

    private void handleRallyRemove(UUID uuid) {
        TimersFaction playerFaction = this.factionsPort.playerFaction(uuid);
        if(playerFaction == null) return;

        playerFaction.clearRallyLocation();

        if(this.expiryMessage() != null) {
            playerFaction.sendMessage(this.expiryMessage());
        }
    }

    private TimersTask scheduleExpiry(UUID uuid, int delay) {
        return this.executor.schedule(() -> {
            try {
                this.factions.remove(uuid);
                this.handleRallyRemove(uuid);
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }
}
