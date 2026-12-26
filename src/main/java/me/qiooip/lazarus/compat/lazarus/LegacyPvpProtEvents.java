package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChange;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtEvents;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Objects;
import java.util.function.Consumer;

public final class LegacyPvpProtEvents implements PvpProtEvents, Listener {

    private final ListenerRegistrar listenerRegistrar;
    private Consumer<PvpProtClaimChange> onChange;

    public LegacyPvpProtEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    @Override
    public void bind(Consumer<PvpProtClaimChange> onChange) {
        this.onChange = Objects.requireNonNull(onChange, "onChange");
        this.listenerRegistrar.register(this);
    }

    @Override
    public void unbind() {
        this.listenerRegistrar.unregister(this);
        this.onChange = null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionClaimChange(FactionClaimChangeEvent event) {
        if(this.onChange == null) return;

        this.onChange.accept(new LegacyPvpProtClaimChange(event));
    }
}
