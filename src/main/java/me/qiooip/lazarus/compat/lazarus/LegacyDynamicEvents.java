package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.handlers.event.LazarusKickEvent;
import me.qiooip.lazarus.modules.dynamic.api.DynamicEvents;
import me.qiooip.lazarus.modules.dynamic.api.DynamicKick;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Objects;
import java.util.function.Consumer;

public final class LegacyDynamicEvents implements DynamicEvents, Listener {

    private final ListenerRegistrar listenerRegistrar;
    private Consumer<DynamicKick> listener;

    public LegacyDynamicEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    @Override
    public void bindKickListener(Consumer<DynamicKick> listener) {
        this.listener = Objects.requireNonNull(listener, "listener");
        this.listenerRegistrar.register(this);
    }

    @Override
    public void unbindKickListener() {
        this.listenerRegistrar.unregister(this);
        this.listener = null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onLazarusKick(LazarusKickEvent event) {
        if(this.listener == null) return;

        this.listener.accept(new LegacyDynamicKick(event));
    }
}
