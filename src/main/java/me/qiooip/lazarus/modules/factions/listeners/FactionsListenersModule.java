package me.qiooip.lazarus.modules.factions.listeners;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersClaims;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersMessages;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersNms;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersScheduler;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersServer;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersSettings;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class FactionsListenersModule implements Module {

    private final ListenerRegistrar listenerRegistrar;
    private final List<Listener> listeners;
    private final FactionsAbilityHandler abilityHandler;
    private final List<Listener> registered;
    private boolean started;

    public FactionsListenersModule(
        ListenerRegistrar listenerRegistrar,
        FactionsApi factions,
        FactionsListenersClaims claims,
        FactionsListenersSettings settings,
        FactionsListenersMessages messages,
        FactionsListenersTimers timers,
        FactionsListenersServer server,
        FactionsListenersNms nms,
        FactionsListenersScheduler scheduler
    ) {
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        Objects.requireNonNull(factions, "factions");
        Objects.requireNonNull(claims, "claims");
        Objects.requireNonNull(settings, "settings");
        Objects.requireNonNull(messages, "messages");
        Objects.requireNonNull(timers, "timers");
        Objects.requireNonNull(server, "server");
        Objects.requireNonNull(nms, "nms");
        Objects.requireNonNull(scheduler, "scheduler");

        this.listeners = new ArrayList<>();
        this.listeners.add(new FactionsBlockListener(factions, claims, settings, messages, server, nms, scheduler));
        this.listeners.add(new FactionsEntityListener(claims, settings));
        this.listeners.add(new FactionsPlayerListener(factions, claims, settings, messages, timers, server));
        this.abilityHandler = new FactionsAbilityHandler(claims, settings, messages, timers);
        this.registered = new ArrayList<>();
    }

    @Override
    public String name() {
        return "factionslisteners";
    }

    @Override
    public void start() {
        if(this.started) return;

        for(Listener listener : this.listeners) {
            this.listenerRegistrar.register(listener);
            this.registered.add(listener);
        }
        this.started = true;
    }

    @Override
    public void stop() {
        if(!this.started) return;

        for(Listener listener : this.registered) {
            this.listenerRegistrar.unregister(listener);
        }
        this.registered.clear();
        this.started = false;
    }

    public FactionsAbilityHandler abilityHandler() {
        return this.abilityHandler;
    }

    public List<Listener> listeners() {
        return this.listeners;
    }
}
