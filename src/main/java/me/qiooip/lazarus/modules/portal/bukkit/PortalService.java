package me.qiooip.lazarus.modules.portal.bukkit;

import me.qiooip.lazarus.modules.portal.api.PortalClaims;
import me.qiooip.lazarus.modules.portal.api.PortalSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.Objects;

public final class PortalService implements Listener {

    private final PortalSettings settings;
    private final PortalClaims claims;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public PortalService(PortalSettings settings, PortalClaims claims,
                         ListenerRegistrar listenerRegistrar) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onNetherPortal(PlayerPortalEvent event) {
        if(!this.settings.netherTranslationEnabled()
            || event.getCause() != TeleportCause.NETHER_PORTAL) return;

        World fromWorld = event.getFrom().getWorld();

        if(fromWorld.getEnvironment() == Environment.NORMAL) {
            Location newTo = event.getFrom().clone();
            newTo.setWorld(event.getTo().getWorld());
            newTo.setX(newTo.getX() / this.settings.netherTranslationValue());
            newTo.setZ(newTo.getZ() / this.settings.netherTranslationValue());

            event.setTo(newTo);
        } else if(fromWorld.getEnvironment() == Environment.NETHER) {
            Location newTo = event.getFrom().clone();
            newTo.setWorld(event.getTo().getWorld());
            newTo.setX(newTo.getX() * this.settings.netherTranslationValue());
            newTo.setZ(newTo.getZ() * this.settings.netherTranslationValue());

            event.setTo(newTo);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onPlayerPortal(PlayerPortalEvent event) {
        World fromWorld = event.getFrom().getWorld();
        World toWorld = event.getTo().getWorld();

        Environment environment = fromWorld.getEnvironment();
        TeleportCause cause = event.getCause();

        if(environment == Environment.NORMAL && cause == TeleportCause.END_PORTAL) {
            Location spawn = this.settings.endSpawn();
            event.setTo(spawn == null ? toWorld.getSpawnLocation() : spawn);
        } else if(environment == Environment.THE_END && cause == TeleportCause.END_PORTAL) {
            Location exit = this.settings.endExit();
            event.setTo(exit == null ? toWorld.getSpawnLocation() : exit);
        } else if(environment == Environment.NETHER && cause == TeleportCause.NETHER_PORTAL) {
            if(!this.claims.isSpawnClaim(event.getFrom())) return;

            event.useTravelAgent(false);

            Location exit = this.settings.netherExit();
            event.setTo(exit == null ? toWorld.getSpawnLocation() : exit);
        } else if(environment == Environment.NORMAL && cause == TeleportCause.NETHER_PORTAL) {
            if(!this.claims.isSpawnClaim(event.getFrom())) return;

            event.useTravelAgent(false);

            Location spawn = this.settings.netherSpawn();
            event.setTo(spawn == null ? toWorld.getSpawnLocation() : spawn);
        }
    }
}
