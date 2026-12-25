package me.qiooip.lazarus.modules.netherportaltrap.support;

import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;

public final class FakeListenerRegistrar implements ListenerRegistrar {

    public final List<Listener> registered = new ArrayList<>();
    public final List<Listener> unregistered = new ArrayList<>();
    public int failOnRegisterCall = -1;

    @Override
    public void register(Listener listener) {
        if(this.failOnRegisterCall == this.registered.size()) {
            throw new IllegalStateException("register failed");
        }
        this.registered.add(listener);
    }

    @Override
    public void unregister(Listener listener) {
        this.unregistered.add(listener);
    }
}
