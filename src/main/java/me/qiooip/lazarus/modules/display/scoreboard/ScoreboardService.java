package me.qiooip.lazarus.modules.display.scoreboard;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionDtrChangeEvent;
import me.qiooip.lazarus.factions.event.FactionRelationChangeEvent;
import me.qiooip.lazarus.factions.event.FactionRenameEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent.LeaveReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.api.DisplayClaims;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayGames;
import me.qiooip.lazarus.modules.display.api.DisplayLunar;
import me.qiooip.lazarus.modules.display.api.DisplayNms;
import me.qiooip.lazarus.modules.display.api.DisplayProfiles;
import me.qiooip.lazarus.modules.display.api.DisplayScheduler;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.modules.display.api.DisplayStaff;
import me.qiooip.lazarus.modules.display.api.ScoreboardAbilities;
import me.qiooip.lazarus.modules.display.api.ScoreboardMessages;
import me.qiooip.lazarus.modules.display.api.ScoreboardPvpClass;
import me.qiooip.lazarus.modules.display.api.ScoreboardSettings;
import me.qiooip.lazarus.modules.display.api.ScoreboardSotw;
import me.qiooip.lazarus.modules.display.api.ScoreboardTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.scoreboard.task.ScoreboardUpdater;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PotionEffectAddEvent;
import org.bukkit.event.entity.PotionEffectEvent;
import org.bukkit.event.entity.PotionEffectExpireEvent;
import org.bukkit.event.entity.PotionEffectRemoveEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ScoreboardService implements Listener, ScoreboardLookup {

    private final ScoreboardSettings settings;
    private final ScoreboardMessages messages;
    private final DisplayServer server;
    private final DisplayScheduler scheduler;
    private final DisplayNms nms;
    private final DisplayProfiles profiles;
    private final DisplayClaims claims;
    private final DisplayGames games;
    private final ScoreboardTimers timers;
    private final DisplayFactions factions;
    private final ScoreboardPvpClass pvpClass;
    private final ScoreboardAbilities abilities;
    private final DisplayFormatting formatting;
    private final DisplayStaff staff;
    private final ListenerRegistrar listenerRegistrar;

    private final Map<UUID, PlayerScoreboard> scoreboards;
    private final Set<UUID> staffSb;

    private ScoreboardUpdater updater;
    private boolean started;
    private boolean stopped;

    public ScoreboardService(
        ScoreboardSettings settings,
        ScoreboardMessages messages,
        DisplayServer server,
        DisplayScheduler scheduler,
        DisplayNms nms,
        DisplayFormatting formatting,
        DisplayFactions factions,
        DisplayClaims claims,
        DisplayStaff staff,
        DisplayProfiles profiles,
        ScoreboardTimers timers,
        ScoreboardAbilities abilities,
        ScoreboardPvpClass pvpClass,
        ScoreboardSotw sotw,
        DisplayGames games,
        DisplayLunar lunar,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = settings;
        this.messages = messages;
        this.server = server;
        this.scheduler = scheduler;
        this.nms = nms;
        this.formatting = formatting;
        this.factions = factions;
        this.claims = claims;
        this.staff = staff;
        this.profiles = profiles;
        this.timers = timers;
        this.abilities = abilities;
        this.pvpClass = pvpClass;
        this.games = games;
        this.listenerRegistrar = listenerRegistrar;

        this.scoreboards = new ConcurrentHashMap<>();
        this.staffSb = new HashSet<>();

        this.updater = new ScoreboardUpdaterImpl(this, settings, server, profiles, claims, games,
            timers, factions, pvpClass, abilities, formatting, staff, scheduler);
    }

    public void start() {
        if(this.started) return;

        this.started = true;
        this.stopped = false;

        this.scheduler.sync(() -> this.server.onlinePlayers().forEach(this::loadScoreboard));
        this.listenerRegistrar.register(this);
    }

    public void stop() {
        if(this.stopped) return;

        this.stopped = true;
        this.updater.cancel();

        this.scoreboards.values().forEach(PlayerScoreboard::unregister);
        this.scoreboards.clear();

        if(this.started) {
            this.listenerRegistrar.unregister(this);
            this.started = false;
        }
    }

    public Map<UUID, PlayerScoreboard> getScoreboards() {
        return this.scoreboards;
    }

    public Set<UUID> getStaffSb() {
        return this.staffSb;
    }

    public ScoreboardUpdater getUpdater() {
        return this.updater;
    }

    public void setUpdater(ScoreboardUpdater scoreboardUpdater) {
        this.updater.cancel();
        this.updater = scoreboardUpdater;
    }

    public void loadScoreboard(Player player) {
        PlayerScoreboard playerScoreboard = this.nms.newPlayerScoreboard(player);
        playerScoreboard.updateTabRelations(this.server.onlinePlayers());

        for(PlayerScoreboard other : this.scoreboards.values()) {
            other.updateRelation(player);
        }

        this.scoreboards.put(player.getUniqueId(), playerScoreboard);
    }

    public void removeScoreboard(Player player) {
        PlayerScoreboard scoreboard = this.scoreboards.remove(player.getUniqueId());

        if(scoreboard != null) {
            scoreboard.unregister();
        }
    }

    public void toggleStaffScoreboard(Player player) {
        if(this.staffSb.contains(player.getUniqueId())) {
            this.staffSb.remove(player.getUniqueId());
            player.sendMessage(this.messages.staffScoreboardEnabled());
            return;
        }

        this.staffSb.add(player.getUniqueId());
        player.sendMessage(this.messages.staffScoreboardDisabled());
    }

    @Override
    public boolean isStaffSb(Player player) {
        return !this.staffSb.contains(player.getUniqueId());
    }

    public PlayerScoreboard getPlayerScoreboard(UUID uuid) {
        return this.scoreboards.get(uuid);
    }

    @Override
    public PlayerScoreboard getPlayerScoreboard(Player player) {
        return this.getPlayerScoreboard(player.getUniqueId());
    }

    public void updateTabRelations(Player player, boolean lunarOnly) {
        this.scheduler.async(() -> {
            for(PlayerScoreboard scoreboard : this.scoreboards.values()) {
                scoreboard.updateRelation(player, lunarOnly);
            }
        });
    }

    public void updateTabRelations(Collection<? extends Player> players, boolean lunarOnly) {
        this.scheduler.async(() -> {
            for(PlayerScoreboard scoreboard : this.scoreboards.values()) {
                scoreboard.updateTabRelations(players, lunarOnly);
            }
        });
    }

    public void updateTabRelations(Collection<Player> updateFor, Collection<? extends Player> toUpdate, boolean lunarOnly) {
        this.scheduler.async(() -> {
            for(Player player : updateFor) {
                PlayerScoreboard scoreboard = this.getPlayerScoreboard(player);

                if(scoreboard != null) {
                    scoreboard.updateTabRelations(toUpdate, lunarOnly);
                }
            }
        });
    }

    private void fixInvisibilityForPlayer(PotionEffectEvent event) {
        if(!(event.getEntity() instanceof Player)) return;
        if(this.server.getPotionEffect(event).getType().getId() != 14) return;

        Player player = (Player) event.getEntity();
        this.updateTabRelations(player, false);
    }

    private void updateFactionPlayer(FactionPlayer fplayer, PlayerFaction faction) {
        Player player = fplayer.getPlayer();
        if(player == null) return;

        this.scheduler.async(() -> {
            Collection<Player> players = faction.getOnlinePlayers();

            this.getPlayerScoreboard(player).updateTabRelations(players);
            this.updateTabRelations(players, Collections.singletonList(player), false);
            this.updateTabRelations(player, true);
        });
    }

    @EventHandler
    public void onPotionEffectAdd(PotionEffectAddEvent event) {
        this.fixInvisibilityForPlayer(event);
    }

    @EventHandler
    public void onPotionEffectRemove(PotionEffectRemoveEvent event) {
        this.fixInvisibilityForPlayer(event);
    }

    @EventHandler
    public void onPotionEffectExpireInvisFix(PotionEffectExpireEvent event) {
        this.fixInvisibilityForPlayer(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoinFaction(PlayerJoinFactionEvent event) {
        this.updateFactionPlayer(event.getFactionPlayer(), event.getFaction());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerLeaveFaction(PlayerLeaveFactionEvent event) {
        if(event.getReason() == LeaveReason.DISBAND) return;

        this.updateFactionPlayer(event.getFactionPlayer(), event.getFaction());
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionRename(FactionRenameEvent event) {
        if(!(event.getFaction() instanceof PlayerFaction)) return;

        PlayerFaction faction = (PlayerFaction) event.getFaction();
        this.updateTabRelations(faction.getOnlinePlayers(), true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionAllyCreate(FactionRelationChangeEvent event) {
        PlayerFaction faction = event.getFaction();
        PlayerFaction targetFaction = event.getTargetFaction();

        List<Player> players = faction.getOnlinePlayers();
        players.addAll(targetFaction.getOnlinePlayers());

        this.updateTabRelations(players, players, false);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDtrChange(FactionDtrChangeEvent event) {
        this.updateTabRelations(event.getFaction().getOnlinePlayers(), true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDisband(FactionDisbandEvent event) {
        if(!(event.getFaction() instanceof PlayerFaction)) return;

        PlayerFaction faction = (PlayerFaction) event.getFaction();
        List<Player> players = faction.getOnlinePlayers();

        for(PlayerFaction ally : faction.getAlliesAsFactions()) {
            players.addAll(ally.getOnlinePlayers());
        }

        this.updateTabRelations(players, players, false);
        this.updateTabRelations(players, true);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.server.bukkitExecutor().execute(() -> this.loadScoreboard(event.getPlayer()));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.scheduler.async(() -> this.removeScoreboard(event.getPlayer()));
    }
}
