package me.qiooip.lazarus.scoreboard;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayWiring;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionDtrChangeEvent;
import me.qiooip.lazarus.factions.event.FactionRelationChangeEvent;
import me.qiooip.lazarus.factions.event.FactionRenameEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.modules.display.ScoreboardModule;
import me.qiooip.lazarus.modules.display.scoreboard.ScoreboardService;
import me.qiooip.lazarus.scoreboard.task.ScoreboardUpdater;
import me.qiooip.lazarus.utils.ManagerEnabler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PotionEffectAddEvent;
import org.bukkit.event.entity.PotionEffectExpireEvent;
import org.bukkit.event.entity.PotionEffectRemoveEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class ScoreboardManager implements Listener, ManagerEnabler {

    private static ScoreboardManager instance;

    private final ScoreboardModule module;
    private final ScoreboardService service;

    public ScoreboardManager() {
        this(LegacyDisplayWiring.createScoreboardModule(Lazarus.getInstance()));
        this.module.start();
    }

    public ScoreboardManager(ScoreboardModule module) {
        this.module = Objects.requireNonNull(module, "module");
        this.service = module.service();
        instance = this;
    }

    public static ScoreboardManager attach(ScoreboardModule module) {
        return new ScoreboardManager(module);
    }

    public static ScoreboardManager getInstance() {
        return instance;
    }

    public Map<UUID, PlayerScoreboard> getScoreboards() {
        return this.service.getScoreboards();
    }

    public Set<UUID> getStaffSb() {
        return this.service.getStaffSb();
    }

    public ScoreboardUpdater getUpdater() {
        return this.service.getUpdater();
    }

    public void disable() {
        this.module.stop();
    }

    public void setUpdater(ScoreboardUpdater scoreboardUpdater) {
        this.service.setUpdater(scoreboardUpdater);
    }

    public void loadScoreboard(Player player) {
        this.service.loadScoreboard(player);
    }

    public void removeScoreboard(Player player) {
        this.service.removeScoreboard(player);
    }

    public void toggleStaffScoreboard(Player player) {
        this.service.toggleStaffScoreboard(player);
    }

    public boolean isStaffSb(Player player) {
        return this.service.isStaffSb(player);
    }

    public PlayerScoreboard getPlayerScoreboard(UUID uuid) {
        return this.service.getPlayerScoreboard(uuid);
    }

    public PlayerScoreboard getPlayerScoreboard(Player player) {
        return this.service.getPlayerScoreboard(player);
    }

    public void updateTabRelations(Player player, boolean lunarOnly) {
        this.service.updateTabRelations(player, lunarOnly);
    }

    public void updateTabRelations(Collection<? extends Player> players, boolean lunarOnly) {
        this.service.updateTabRelations(players, lunarOnly);
    }

    public void updateTabRelations(Collection<Player> updateFor, Collection<? extends Player> toUpdate, boolean lunarOnly) {
        this.service.updateTabRelations(updateFor, toUpdate, lunarOnly);
    }

    @EventHandler
    public void onPotionEffectAdd(PotionEffectAddEvent event) {
        this.service.onPotionEffectAdd(event);
    }

    @EventHandler
    public void onPotionEffectRemove(PotionEffectRemoveEvent event) {
        this.service.onPotionEffectRemove(event);
    }

    @EventHandler
    public void onPotionEffectExpireInvisFix(PotionEffectExpireEvent event) {
        this.service.onPotionEffectExpireInvisFix(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoinFaction(PlayerJoinFactionEvent event) {
        this.service.onPlayerJoinFaction(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerLeaveFaction(PlayerLeaveFactionEvent event) {
        this.service.onPlayerLeaveFaction(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionRename(FactionRenameEvent event) {
        this.service.onFactionRename(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionAllyCreate(FactionRelationChangeEvent event) {
        this.service.onFactionAllyCreate(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDtrChange(FactionDtrChangeEvent event) {
        this.service.onFactionDtrChange(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDisband(FactionDisbandEvent event) {
        this.service.onFactionDisband(event);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.service.onPlayerJoin(event);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.service.onPlayerQuit(event);
    }
}
