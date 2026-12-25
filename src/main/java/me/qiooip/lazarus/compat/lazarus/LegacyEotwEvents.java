package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.event.FactionCreateEvent;
import me.qiooip.lazarus.factions.event.FactionCreateEvent.FactionType;
import me.qiooip.lazarus.modules.eotw.api.EotwEvents;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Objects;
import java.util.function.Consumer;

public final class LegacyEotwEvents implements EotwEvents, Listener {

    private final ListenerRegistrar listenerRegistrar;
    private Consumer<String> onPlayerFactionCreate;

    public LegacyEotwEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    @Override
    public void bind(Consumer<String> onPlayerFactionCreate) {
        this.onPlayerFactionCreate = Objects.requireNonNull(onPlayerFactionCreate,
            "onPlayerFactionCreate");
        this.listenerRegistrar.register(this);
    }

    @Override
    public void unbind() {
        this.listenerRegistrar.unregister(this);
        this.onPlayerFactionCreate = null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionCreate(FactionCreateEvent event) {
        if(event.getFactionType() != FactionType.PLAYER_FACTION) return;
        if(this.onPlayerFactionCreate == null) return;

        this.onPlayerFactionCreate.accept(event.getFactionName());
    }
}
