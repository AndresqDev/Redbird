package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.listeners.BlockEventListener;
import me.qiooip.lazarus.factions.listeners.EntityEventListener;
import me.qiooip.lazarus.factions.listeners.PlayerEventListener;
import me.qiooip.lazarus.modules.factions.api.FactionsDeathbanHandler;
import me.qiooip.lazarus.modules.factions.api.FactionsListeners;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class LegacyFactionsListeners implements FactionsListeners {

    private final Plugin plugin;
    private final List<Listener> registered;

    public LegacyFactionsListeners(Plugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.registered = new ArrayList<>();
    }

    @Override
    public void register(FactionsDeathbanHandler deathbanHandler) {
        Objects.requireNonNull(deathbanHandler, "deathbanHandler");
        if(!this.registered.isEmpty()) return;

        this.registerListener(new LegacyFactionsDeathbanListener(deathbanHandler));
        this.registerListener(new BlockEventListener());
        this.registerListener(new EntityEventListener());
        this.registerListener(new PlayerEventListener());
    }

    @Override
    public void unregister() {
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
