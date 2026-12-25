package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.games.king.event.KingKilledEvent;
import me.qiooip.lazarus.modules.king.api.KingEvents;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.function.BiConsumer;

public final class LegacyKingEvents implements KingEvents, Listener {

    private final ListenerRegistrar listenerRegistrar;
    private BiConsumer<Player, Player> killedListener;

    public LegacyKingEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = listenerRegistrar;
    }

    @Override
    public void fireKingKilled(Player king, Player killer) {
        new KingKilledEvent(king, killer);
    }

    @Override
    public void bindKilledListener(BiConsumer<Player, Player> listener) {
        this.killedListener = listener;
        this.listenerRegistrar.register(this);
    }

    @Override
    public void unbindKilledListener() {
        this.listenerRegistrar.unregister(this);
        this.killedListener = null;
    }

    @EventHandler
    public void onKingKilled(KingKilledEvent event) {
        if(this.killedListener == null) return;

        this.killedListener.accept(event.getKing(), event.getKiller());
    }
}
