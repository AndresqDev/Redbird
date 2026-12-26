package me.qiooip.lazarus.modules.display.tab;

import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionRenameEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent.LeaveReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.api.DisplayClaims;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayGames;
import me.qiooip.lazarus.modules.display.api.DisplayNms;
import me.qiooip.lazarus.modules.display.api.DisplayProfiles;
import me.qiooip.lazarus.modules.display.api.DisplayScheduler;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.modules.display.api.DisplayStaff;
import me.qiooip.lazarus.modules.display.api.TabConfig;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.tab.module.TabModule;
import me.qiooip.lazarus.tab.task.TabUpdater;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TabService implements Listener, TabLookup {

    private final DisplayServer server;
    private final DisplayScheduler scheduler;
    private final DisplayNms nms;
    private final DisplayFactions factions;
    private final DisplayClaims claims;
    private final DisplayStaff staff;
    private final DisplayProfiles profiles;
    private final DisplayGames games;
    private final DisplayFormatting formatting;
    private final ListenerRegistrar listenerRegistrar;

    private final Map<UUID, PlayerTab> tabs;
    private final PlayerListModule playerListModule;
    private TabUpdater updater;
    private boolean started;
    private boolean stopped;

    public TabService(
        TabConfig config,
        DisplayServer server,
        DisplayScheduler scheduler,
        DisplayNms nms,
        DisplayFormatting formatting,
        DisplayFactions factions,
        DisplayClaims claims,
        DisplayStaff staff,
        DisplayProfiles profiles,
        DisplayGames games,
        ListenerRegistrar listenerRegistrar
    ) {
        this.server = server;
        this.scheduler = scheduler;
        this.nms = nms;
        this.factions = factions;
        this.claims = claims;
        this.staff = staff;
        this.profiles = profiles;
        this.games = games;
        this.formatting = formatting;
        this.listenerRegistrar = listenerRegistrar;

        this.updater = new TabUpdaterImpl(this, config, server, scheduler, formatting, factions,
            claims, staff, profiles, games);
        this.tabs = new ConcurrentHashMap<>();
        this.playerListModule = new PlayerListModule(config, factions);
    }

    public void start() {
        if(this.started) return;

        this.started = true;
        this.stopped = false;

        this.server.onlinePlayers().forEach(this::loadTab);
        this.listenerRegistrar.register(this);
    }

    public void stop() {
        if(this.stopped) return;

        this.stopped = true;
        this.updater.cancel();

        this.server.onlinePlayers().forEach(player -> {
            PlayerTab tab = this.getTab(player);
            if(tab != null) tab.unregister();
        });

        this.tabs.clear();

        if(this.started) {
            this.listenerRegistrar.unregister(this);
            this.started = false;
        }
    }

    public void setUpdater(TabUpdater tabUpdater) {
        this.updater.cancel();
        this.updater = tabUpdater;
    }

    public TabUpdater getUpdater() {
        return this.updater;
    }

    public void loadTab(Player player) {
        PlayerTab tab = this.nms.newPlayerTab(player);

        this.tabs.put(player.getUniqueId(), tab);
        this.updater.initialSet(tab);

        if(this.nms.clientVersion(player) >= 47) {
            this.nms.sendHeaderAndFooter(player);
        }

        PlayerFaction faction = this.factions.getPlayerFaction(player);
        if(faction == null) return;

        this.scheduler.async(() -> {
            for(Player online : faction.getOnlinePlayers()) {
                PlayerTab onlineTab = this.getTab(online);

                if(onlineTab != null) {
                    this.playerListModule.apply(onlineTab, faction);
                }
            }
        });
    }

    public void removeTab(Player player) {
        PlayerTab playerTab = this.tabs.remove(player.getUniqueId());

        if(playerTab != null) {
            playerTab.unregister();
        }

        PlayerFaction faction = this.factions.getPlayerFaction(player);

        if(faction != null) {
            for(Player online : faction.getOnlinePlayers()) {
                this.playerListModule.apply(this.getTab(online), faction);
            }
        }
    }

    @Override
    public PlayerTab getTab(Player player) {
        return this.tabs.get(player.getUniqueId());
    }

    public void registerTabModule(TabModule tabModule) {
        this.updater.registerTabModule(tabModule);
    }

    public void updateFactionPlayerList(PlayerFaction faction) {
        for(Player online : faction.getOnlinePlayers()) {
            this.playerListModule.apply(this.getTab(online), faction);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionRename(FactionRenameEvent event) {
        if(!(event.getFaction() instanceof PlayerFaction)) return;
        this.scheduler.async(() -> this.updateFactionPlayerList((PlayerFaction) event.getFaction()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoinFaction(PlayerJoinFactionEvent event) {
        this.scheduler.async(() -> this.updateFactionPlayerList(event.getFaction()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerLeaveFaction(PlayerLeaveFactionEvent event) {
        if(event.getReason() == LeaveReason.DISBAND) return;

        this.scheduler.async(() -> {
            this.updateFactionPlayerList(event.getFaction());
            Player player = event.getFactionPlayer().getPlayer();

            if(player != null) {
                this.playerListModule.clearFactionPlayerList(this.getTab(player));
            }
        });
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDisband(FactionDisbandEvent event) {
        if(!(event.getFaction() instanceof PlayerFaction)) return;
        PlayerFaction playerFaction = (PlayerFaction) event.getFaction();

        this.scheduler.async(() -> playerFaction.getOnlinePlayers().forEach(online ->
            this.playerListModule.clearFactionPlayerList(this.getTab(online))));
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.scheduler.syncLater(() -> this.loadTab(event.getPlayer()), 5L);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.scheduler.async(() -> this.removeTab(event.getPlayer()));
    }
}
