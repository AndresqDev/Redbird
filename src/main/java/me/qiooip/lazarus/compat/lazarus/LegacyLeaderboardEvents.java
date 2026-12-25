package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.event.FactionDataChangeEvent;
import me.qiooip.lazarus.factions.event.FactionDataType;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionRenameEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.handlers.leaderboard.entry.UuidCacheEntry;
import me.qiooip.lazarus.handlers.leaderboard.event.LeaderboardUpdateEvent;
import me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType;
import me.qiooip.lazarus.hologram.type.LeaderboardHologramType;
import me.qiooip.lazarus.modules.leaderboard.api.FactionBoardType;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardEventListener;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardEvents;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactionSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardPlayerSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.event.PlayerUsernameChangeEvent;
import me.qiooip.lazarus.userdata.event.UserdataValueChangeEvent;
import me.qiooip.lazarus.userdata.event.UserdataValueType;
import me.qiooip.lazarus.utils.Tasks;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.NavigableSet;
import java.util.UUID;

public final class LegacyLeaderboardEvents implements LeaderboardEvents, Listener {

    private final ListenerRegistrar listenerRegistrar;
    private LeaderboardEventListener listener;

    public LegacyLeaderboardEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = listenerRegistrar;
    }

    @Override
    public void bind(LeaderboardEventListener listener) {
        this.listener = listener;
        this.listenerRegistrar.register(this);
    }

    @Override
    public void unbind() {
        this.listenerRegistrar.unregister(this);
        this.listener = null;
    }

    @Override
    public void fireUpdate(PlayerBoardType type) {
        this.fireLegacyUpdate(new UpdateType(playerHologramType(type)));
    }

    @Override
    public void fireUpdate(FactionBoardType type) {
        this.fireLegacyUpdate(new UpdateType(factionHologramType(type)));
    }

    @Override
    public void fireUpdate(LeaderboardType type) {
        this.fireLegacyUpdate(type);
    }

    private void fireLegacyUpdate(LeaderboardType type) {
        new LeaderboardUpdateEvent(type);
    }

    private static LeaderboardHologramType playerHologramType(PlayerBoardType type) {
        switch(type) {
            case KILLS: return LeaderboardHologramType.PLAYER_KILLS;
            case DEATHS: return LeaderboardHologramType.PLAYER_DEATHS;
            case BALANCE: return LeaderboardHologramType.PLAYER_BALANCE;
            case KILLSTREAK: return LeaderboardHologramType.PLAYER_HIGHEST_KILLSTREAK;
            default: throw new IllegalArgumentException("Unknown player leaderboard: " + type);
        }
    }

    private static LeaderboardHologramType factionHologramType(FactionBoardType type) {
        switch(type) {
            case KILLS: return LeaderboardHologramType.FACTION_KILLS;
            case POINTS: return LeaderboardHologramType.FACTION_POINTS;
            case BALANCE: return LeaderboardHologramType.FACTION_BALANCE;
            case KOTHS_CAPPED: return LeaderboardHologramType.FACTION_KOTHS_CAPPED;
            default: throw new IllegalArgumentException("Unknown faction leaderboard: " + type);
        }
    }

    private static PlayerBoardType playerBoardType(UserdataValueType type) {
        switch(type) {
            case KILLS: return PlayerBoardType.KILLS;
            case DEATHS: return PlayerBoardType.DEATHS;
            case BALANCE: return PlayerBoardType.BALANCE;
            case HIGHEST_KILLSTREAK: return PlayerBoardType.KILLSTREAK;
            default: throw new IllegalArgumentException(
                "PlayerLeaderboardType for '" + type.name() + "' couldn't be found");
        }
    }

    private static FactionBoardType factionBoardType(FactionDataType type) {
        switch(type) {
            case KILLS: return FactionBoardType.KILLS;
            case POINTS: return FactionBoardType.POINTS;
            case BALANCE: return FactionBoardType.BALANCE;
            case KOTHS_CAPPED: return FactionBoardType.KOTHS_CAPPED;
            default: throw new IllegalArgumentException(
                "FactionLeaderboardType for '" + type.name() + "' couldn't be found");
        }
    }

    @EventHandler
    public void onPlayerUsernameChange(PlayerUsernameChangeEvent event) {
        if(this.listener == null) return;

        Userdata userdata = event.getUserdata();
        this.listener.onPlayerUsernameChange(new LeaderboardPlayerSnapshot(userdata.getUuid(), userdata.getName(),
            userdata.getKills(), userdata.getDeaths(), userdata.getBalance(), userdata.getHighestKillstreak()),
            event.getNewName());
    }

    @EventHandler
    public void onUserdataValueChange(UserdataValueChangeEvent event) {
        if(this.listener == null) return;

        Userdata userdata = event.getUserdata();
        this.listener.onPlayerValueChange(userdata.getUuid(), userdata.getName(),
            playerBoardType(event.getType()), event.getNewValue().intValue());
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionRename(FactionRenameEvent event) {
        if(this.listener == null) return;
        if(!(event.getFaction() instanceof PlayerFaction)) return;

        PlayerFaction faction = (PlayerFaction) event.getFaction();
        this.listener.onFactionRename(new LeaderboardFactionSnapshot(faction.getId(), faction.getName(),
            faction.getKills(), faction.getPoints(), faction.getBalance(), faction.getKothsCapped()),
            event.getNewName());
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDisband(FactionDisbandEvent event) {
        if(this.listener == null) return;

        Faction faction = event.getFaction();
        if(!(faction instanceof PlayerFaction)) return;

        LeaderboardEventListener current = this.listener;
        UUID factionId = faction.getId();
        Tasks.async(() -> current.onFactionDisband(factionId));
    }

    @EventHandler
    public void onFactionDataChange(FactionDataChangeEvent event) {
        if(this.listener == null) return;

        PlayerFaction faction = event.getFaction();
        this.listener.onFactionValueChange(faction.getId(), faction.getName(),
            factionBoardType(event.getType()), event.getNewValue().intValue());
    }

    private static final class UpdateType implements LeaderboardType {

        private final LeaderboardHologramType hologramType;

        private UpdateType(LeaderboardHologramType hologramType) {
            this.hologramType = hologramType;
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getLineFormat() {
            return null;
        }

        @Override
        public LeaderboardHologramType getHologramType() {
            return this.hologramType;
        }

        @Override
        public NavigableSet<UuidCacheEntry<Integer>> getLeaderboard() {
            return null;
        }
    }
}
