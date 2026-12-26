package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import me.qiooip.lazarus.modules.factions.api.FactionsDeathbanHandler;
import me.qiooip.lazarus.modules.factions.api.FactionsListeners;
import me.qiooip.lazarus.modules.factions.listeners.FactionsListenersModule;
import me.qiooip.lazarus.platform.bukkit.events.BukkitListenerRegistrar;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class LegacyFactionsListenersModule implements FactionsListeners {

    private final Plugin plugin;
    private final FactionsApi api;
    private final List<Listener> registered;
    private FactionsListenersModule module;

    public LegacyFactionsListenersModule(Plugin plugin) {
        this(plugin, null);
    }

    public LegacyFactionsListenersModule(Plugin plugin, FactionsApi api) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.api = api;
        this.registered = new ArrayList<>();
    }

    @Override
    public void register(FactionsDeathbanHandler deathbanHandler) {
        Objects.requireNonNull(deathbanHandler, "deathbanHandler");
        if(this.module != null || !this.registered.isEmpty()) return;

        FactionsApi factionsApi = this.api != null ? this.api
            : deathbanHandler instanceof FactionsApi ? (FactionsApi) deathbanHandler : null;
        if(factionsApi == null) {
            throw new IllegalStateException("FactionsApi is required to register faction listeners");
        }

        Listener deathbanListener = new LegacyFactionsDeathbanListener(deathbanHandler);
        this.registerListener(deathbanListener);

        this.module = new FactionsListenersModule(
            new BukkitListenerRegistrar(this.plugin),
            factionsApi,
            new LegacyFactionsListenersClaims(),
            new LegacyFactionsListenersSettings(),
            new LegacyFactionsListenersMessages(),
            new LegacyFactionsListenersTimers(),
            new LegacyFactionsListenersServer(),
            new LegacyFactionsListenersNms(),
            new LegacyFactionsListenersScheduler());
        this.module.start();

        this.registerListener(new LegacyFactionsAbilityBridge(this.module.abilityHandler()));
    }

    @Override
    public void unregister() {
        if(this.module != null) {
            this.module.stop();
            this.module = null;
        }
        for(Listener listener : this.registered) {
            HandlerList.unregisterAll(listener);
        }
        this.registered.clear();
    }

    private void registerListener(Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, this.plugin);
        this.registered.add(listener);
    }
}
