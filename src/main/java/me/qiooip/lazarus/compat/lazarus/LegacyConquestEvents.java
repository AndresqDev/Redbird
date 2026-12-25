package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.event.FactionCreateEvent;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.modules.conquest.api.ConquestEvents;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.utils.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Objects;

public final class LegacyConquestEvents implements ConquestEvents, Listener {

    private final ListenerRegistrar listenerRegistrar;

    public LegacyConquestEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    @Override
    public void bind() {
        this.listenerRegistrar.register(this);
    }

    @Override
    public void unbind() {
        this.listenerRegistrar.unregister(this);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionCreate(FactionCreateEvent event) {
        Tasks.async(() -> {
            PlayerFaction faction = FactionsManager.getInstance().getPlayerFactionByName(event.getFactionName());
            if(faction == null) return;

            Player leader = faction.getLeader().getPlayer();
            if(leader == null) return;

            Lazarus.getInstance().getConquestManager().togglePlayerCapzone(leader, true);
        });
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDisband(FactionDisbandEvent event) {
        if(!(event.getFaction() instanceof PlayerFaction)) return;

        PlayerFaction faction = (PlayerFaction) event.getFaction();
        RunningConquest runningConquest = Lazarus.getInstance().getConquestManager().getRunningConquest();
        runningConquest.getFactionPoints().remove(faction);

        faction.getOnlinePlayers().forEach(online -> Lazarus.getInstance().getConquestManager()
            .togglePlayerCapzone(online, false));
    }
}
