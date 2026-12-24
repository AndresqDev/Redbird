package me.qiooip.lazarus.modules.profiles.support;

import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;

public final class RecordingListenerRegistrar implements ListenerRegistrar {

    public final List<Listener> registered = new ArrayList<>();
    public final List<Listener> unregistered = new ArrayList<>();
    public final List<String> trace = new ArrayList<>();
    public Runnable beforeRegister;
    public boolean failOnRegister;

    @Override
    public void register(Listener listener) {
        this.trace.add("register");

        if(this.beforeRegister != null) {
            this.beforeRegister.run();
        }

        if(this.failOnRegister) {
            throw new IllegalStateException("register failed");
        }

        this.registered.add(listener);
    }

    @Override
    public void unregister(Listener listener) {
        this.trace.add("unregister");
        this.unregistered.add(listener);
    }
}
