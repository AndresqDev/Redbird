package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;

public final class FakeDynamicListenerRegistrar implements ListenerRegistrar {

    public final List<Listener> registered = new ArrayList<>();
    public final List<Listener> unregistered = new ArrayList<>();

    @Override
    public void register(Listener listener) {
        this.registered.add(listener);
    }

    @Override
    public void unregister(Listener listener) {
        this.unregistered.add(listener);
    }
}
