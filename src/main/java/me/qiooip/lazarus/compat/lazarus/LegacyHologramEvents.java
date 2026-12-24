package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.handlers.leaderboard.event.LeaderboardUpdateEvent;
import me.qiooip.lazarus.modules.hologram.api.HologramEvents;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.function.Consumer;

public final class LegacyHologramEvents implements HologramEvents, Listener {

    private final ListenerRegistrar listenerRegistrar;
    private Consumer<LeaderboardKind> listener;

    public LegacyHologramEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = listenerRegistrar;
    }

    @Override
    public void bind(Consumer<LeaderboardKind> listener) {
        this.listener = listener;
        this.listenerRegistrar.register(this);
    }

    @Override
    public void unbind() {
        this.listenerRegistrar.unregister(this);
        this.listener = null;
    }

    @EventHandler
    public void onLeaderboardUpdate(LeaderboardUpdateEvent event) {
        if(this.listener == null) return;

        this.listener.accept(LeaderboardKind.valueOf(event.getType().name()));
    }
}
