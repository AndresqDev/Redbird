package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;

public final class RecordingFactionsListenerRegistrar implements ListenerRegistrar {

    public final List<Listener> registered = new ArrayList<>();
    public final List<Listener> unregistered = new ArrayList<>();
    public boolean failOnRegister;

    @Override
    public void register(Listener listener) {
        if(this.failOnRegister) {
            throw new IllegalStateException("register failed");
        }
        this.registered.add(listener);
    }

    @Override
    public void unregister(Listener listener) {
        this.unregistered.add(listener);
    }
}
