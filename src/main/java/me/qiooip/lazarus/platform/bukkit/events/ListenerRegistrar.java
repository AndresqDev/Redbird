package me.qiooip.lazarus.platform.bukkit.events;

import org.bukkit.event.Listener;

public interface ListenerRegistrar {

    void register(Listener listener);

    void unregister(Listener listener);
}
