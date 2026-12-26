package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFaction;
import me.qiooip.lazarus.modules.timers.api.TimersFactions;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersScheduler;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTask;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class DtrRegenTimerCore extends SystemTimerCore {

    private final TimersSettings settings;
    private final TimersScheduler scheduler;
    private final TimersFactions factions;
    private final Set<TimersFaction> regeneratingFactions;

    public DtrRegenTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersBroadcasts broadcasts,
        TimersSettings settings,
        TimersScheduler scheduler,
        TimersFactions factions
    ) {
        super(executor, events, formatting, persistence, broadcasts, "DtrRegenTimer", 0, false);
        this.settings = settings;
        this.scheduler = scheduler;
        this.factions = factions;
        this.regeneratingFactions = new HashSet<>();
    }

    @Override
    public void cancel() {
        if(this.timer != null) {
            this.timer.cancel(true);
        }

        this.regeneratingFactions.clear();
    }

    public void startRegenTask() {
        this.timer = this.scheduleExpiry();

        for(TimersFaction faction : this.factions.playerFactions()) {
            this.addFaction(faction, faction.dtr());
        }
    }

    public void addFaction(TimersFaction faction, double factionDtr) {
        if(factionDtr < faction.maxDtr() && !faction.frozen()) {
            this.regeneratingFactions.add(faction);
        }
    }

    public void removeFaction(TimersFaction faction) {
        this.regeneratingFactions.remove(faction);
    }

    private void handleDtrUpdate() {
        if(this.regeneratingFactions.isEmpty()) return;

        this.scheduler.async(() -> {
            for(TimersFaction faction : new ArrayList<>(this.regeneratingFactions)) {
                faction.setDtr(faction.dtr() + this.settings.factionDtrRegenPerMinute());
            }
        });
    }

    private TimersTask scheduleExpiry() {
        return this.executor.scheduleAtFixedRate(() -> {
            try {
                this.handleDtrUpdate();
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, 1L, 1L, TimeUnit.MINUTES);
    }
}
