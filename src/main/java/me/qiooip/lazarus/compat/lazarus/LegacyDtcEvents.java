package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.games.dtc.event.DtcDestroyedEvent;
import me.qiooip.lazarus.games.dtc.event.DtcStartEvent;
import me.qiooip.lazarus.games.dtc.event.DtcStopEvent;
import me.qiooip.lazarus.modules.dtc.api.DtcEvents;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.function.Consumer;

public final class LegacyDtcEvents implements DtcEvents, Listener {

    private final ListenerRegistrar listenerRegistrar;
    private Consumer<Player> destroyedListener;

    public LegacyDtcEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = listenerRegistrar;
    }

    @Override
    public void fireStart(DtcData data) {
        new DtcStartEvent(data);
    }

    @Override
    public void fireStop(DtcData data) {
        new DtcStopEvent(data);
    }

    @Override
    public void fireDestroyed(DtcData data, Player winner) {
        new DtcDestroyedEvent(data, winner);
    }

    @Override
    public void bindDestroyedListener(Consumer<Player> listener) {
        this.destroyedListener = listener;
        this.listenerRegistrar.register(this);
    }

    @Override
    public void unbindDestroyedListener() {
        this.listenerRegistrar.unregister(this);
        this.destroyedListener = null;
    }

    @EventHandler
    public void onDtcDestroyed(DtcDestroyedEvent event) {
        if(this.destroyedListener == null) return;

        this.destroyedListener.accept(event.getWinner());
    }
}
