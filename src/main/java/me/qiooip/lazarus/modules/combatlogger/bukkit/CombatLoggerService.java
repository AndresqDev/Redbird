package me.qiooip.lazarus.modules.combatlogger.bukkit;

import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerApi;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerEvents;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerHandle;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerMetadata;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerProtections;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class CombatLoggerService implements CombatLoggerApi, Listener {

    private static final String BYPASS_PERMISSION = "lazarus.combatlogger.bypass";

    private final CombatLoggers loggers;
    private final CombatLoggerEvents events;
    private final CombatLoggerProtections protections;
    private final CombatLoggerMetadata metadata;
    private final ListenerRegistrar listenerRegistrar;
    private final Map<UUID, CombatLoggerHandle> combatLoggers;
    private boolean kickAll;
    private boolean listenerRegistered;
    private boolean started;

    public CombatLoggerService(
        CombatLoggers loggers,
        CombatLoggerEvents events,
        CombatLoggerProtections protections,
        CombatLoggerMetadata metadata,
        ListenerRegistrar listenerRegistrar
    ) {
        this.loggers = Objects.requireNonNull(loggers, "loggers");
        this.events = Objects.requireNonNull(events, "events");
        this.protections = Objects.requireNonNull(protections, "protections");
        this.metadata = Objects.requireNonNull(metadata, "metadata");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.combatLoggers = new HashMap<>();
    }

    public void start() {
        if(this.started) return;

        this.loggers.registerType();
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
        this.started = true;
    }

    public void stop() {
        try {
            this.combatLoggers.values().forEach(CombatLoggerHandle::removeCombatLogger);
            this.combatLoggers.clear();
        } finally {
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }
            this.started = false;
        }
    }

    @Override
    public CombatLoggerHandle removeCombatLogger(UUID uuid) {
        return this.combatLoggers.remove(uuid);
    }

    @Override
    public void setKickAll(boolean kickAll) {
        this.kickAll = kickAll;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        this.metadata.removeLoginLogoutMetadata(player);

        CombatLoggerHandle combatLogger = this.removeCombatLogger(player.getUniqueId());
        if(combatLogger == null) return;

        player.setHealth(combatLogger.getCombatLoggerHealth());
        player.teleport(combatLogger.getCombatLoggerLocation());
        combatLogger.handleEffectChanges(player);
        combatLogger.removeCombatLogger();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        if(this.kickAll || this.protections.isZeroHealth(player)
            || player.hasPermission(BYPASS_PERMISSION)) return;

        if(this.metadata.hasLogoutMetadata(player)) {
            this.metadata.removeLogoutMetadata(player);
            return;
        }

        if(this.protections.isPvpProtectionActive(player)) return;
        if(this.protections.isUnderSotwProtection(player)) return;
        if(this.protections.isInStaffModeOrVanished(player)) return;
        if(this.protections.isSafezone(player)) return;

        if(!this.events.isSpawnCancelled(player)) {
            this.combatLoggers.put(player.getUniqueId(),
                this.loggers.spawn(player.getWorld(), player));
        }
    }
}
