package me.qiooip.lazarus.modules.leaderboard.bukkit;

import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.entry.UuidCacheEntry;
import me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType;
import me.qiooip.lazarus.modules.leaderboard.api.FactionBoardType;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardEventListener;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardEvents;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactionSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactions;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardLoadResult;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardLog;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessage;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardPlayerSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardRepository;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import org.bukkit.command.CommandSender;

import java.util.HashSet;
import java.util.List;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentSkipListSet;

public final class LeaderboardService implements LeaderboardApi, LeaderboardEventListener {

    private final LeaderboardRepository repository;
    private final LeaderboardMessages messages;
    private final LeaderboardEvents events;
    private final LeaderboardFactions factions;
    private final LeaderboardLog log;

    private PlayerCacheHolder playerCacheHolder;
    private FactionCacheHolder factionCacheHolder;
    private boolean listenerBound;
    private boolean started;

    public LeaderboardService(
        LeaderboardRepository repository,
        LeaderboardMessages messages,
        LeaderboardEvents events,
        LeaderboardFactions factions,
        LeaderboardLog log
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.events = Objects.requireNonNull(events, "events");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.log = Objects.requireNonNull(log, "log");
    }

    public void start() {
        LeaderboardLoadResult result = this.repository.load();
        this.playerCacheHolder = result.getPlayers();
        this.factionCacheHolder = result.getFactions();
        this.events.bind(this);
        this.listenerBound = true;
        this.started = true;
    }

    public void stop() {
        try {
            if(this.started) {
                this.repository.save(this.playerCacheHolder, this.factionCacheHolder);
            }
        } finally {
            try {
                if(this.listenerBound) {
                    this.events.unbind();
                    this.listenerBound = false;
                }
            } finally {
                this.started = false;
            }
        }
    }

    @Override
    public PlayerCacheHolder getPlayerCacheHolder() {
        return this.playerCacheHolder;
    }

    @Override
    public FactionCacheHolder getFactionCacheHolder() {
        return this.factionCacheHolder;
    }

    private NavigableSet<UuidCacheEntry<Integer>> playerLeaderboard(PlayerBoardType type) {
        switch(type) {
            case KILLS: return this.playerCacheHolder.getTopKills();
            case DEATHS: return this.playerCacheHolder.getTopDeaths();
            case BALANCE: return this.playerCacheHolder.getTopBalance();
            case KILLSTREAK: return this.playerCacheHolder.getTopHighestKillstreak();
            default: throw new IllegalArgumentException("Unknown player leaderboard: " + type);
        }
    }

    private NavigableSet<UuidCacheEntry<Integer>> factionLeaderboard(FactionBoardType type) {
        switch(type) {
            case KILLS: return this.factionCacheHolder.getTopKills();
            case POINTS: return this.factionCacheHolder.getTopPoints();
            case BALANCE: return this.factionCacheHolder.getTopBalance();
            case KOTHS_CAPPED: return this.factionCacheHolder.getTopKothsCapped();
            default: throw new IllegalArgumentException("Unknown faction leaderboard: " + type);
        }
    }

    private static boolean updateCacheEntry(NavigableSet<UuidCacheEntry<Integer>> leaderboard, UUID key,
                                            String name, int newValue) {
        boolean updated = leaderboard.removeIf(entry -> entry.getKey().equals(key));
        leaderboard.add(new UuidCacheEntry<>(key, name, newValue));

        if(leaderboard.size() > 10) {
            leaderboard.pollLast();
            updated = true;
        }

        return updated;
    }

    public void updatePlayerValue(UUID key, String name, PlayerBoardType type, int newValue) {
        boolean updated = updateCacheEntry(this.playerLeaderboard(type), key, name, newValue);
        if(updated) {
            this.events.fireUpdate(type);
        }
    }

    public void updateFactionValue(UUID key, String name, FactionBoardType type, int newValue) {
        boolean updated = updateCacheEntry(this.factionLeaderboard(type), key, name, newValue);
        if(updated) {
            this.events.fireUpdate(type);
        }
    }

    @Override
    public void updateCacheValue(LeaderboardType type, UUID key, String name, int newValue) {
        boolean updated = updateCacheEntry(type.getLeaderboard(), key, name, newValue);
        if(updated) {
            this.events.fireUpdate(type);
        }
    }

    @Override
    public void onPlayerUsernameChange(LeaderboardPlayerSnapshot snapshot, String newName) {
        this.updatePlayerValue(snapshot.getUuid(), newName, PlayerBoardType.KILLS, snapshot.getKills());
        this.updatePlayerValue(snapshot.getUuid(), newName, PlayerBoardType.DEATHS, snapshot.getDeaths());
        this.updatePlayerValue(snapshot.getUuid(), newName, PlayerBoardType.BALANCE, snapshot.getBalance());
        this.updatePlayerValue(snapshot.getUuid(), newName, PlayerBoardType.KILLSTREAK,
            snapshot.getHighestKillstreak());
    }

    @Override
    public void onPlayerValueChange(UUID playerId, String playerName, PlayerBoardType type, int newValue) {
        this.updatePlayerValue(playerId, playerName, type, newValue);
    }

    @Override
    public void onFactionRename(LeaderboardFactionSnapshot snapshot, String newName) {
        this.updateFactionValue(snapshot.getId(), newName, FactionBoardType.KILLS, snapshot.getKills());
        this.updateFactionValue(snapshot.getId(), newName, FactionBoardType.POINTS, snapshot.getPoints());
        this.updateFactionValue(snapshot.getId(), newName, FactionBoardType.BALANCE, snapshot.getBalance());
        this.updateFactionValue(snapshot.getId(), newName, FactionBoardType.KOTHS_CAPPED,
            snapshot.getKothsCapped());
    }

    @Override
    public void onFactionValueChange(UUID factionId, String factionName, FactionBoardType type, int newValue) {
        this.updateFactionValue(factionId, factionName, type, newValue);
    }

    @Override
    public void onFactionDisband(UUID factionId) {
        Set<FactionBoardType> containingLeaderboards = new HashSet<>();

        for(FactionBoardType type : FactionBoardType.values()) {
            boolean removed = this.factionLeaderboard(type).removeIf(entry -> entry.getKey().equals(factionId));
            if(removed) {
                containingLeaderboards.add(type);
            }
        }

        if(!containingLeaderboards.isEmpty()) {
            this.reCacheFactionsOnDisband(containingLeaderboards);
        }
    }

    @Override
    public void removeFactionOnDisband(UUID factionId) {
        this.onFactionDisband(factionId);
    }

    private void reCacheFactionsOnDisband(Set<FactionBoardType> leaderboardTypes) {
        List<LeaderboardFactionSnapshot> playerFactions = this.factions.getPlayerFactions();

        for(FactionBoardType type : leaderboardTypes) {
            Set<UuidCacheEntry<Integer>> newSet = new ConcurrentSkipListSet<>();

            for(LeaderboardFactionSnapshot faction : playerFactions) {
                int value = this.factionValue(faction, type);
                newSet.add(new UuidCacheEntry<>(faction.getId(), faction.getName(), value));
            }

            NavigableSet<UuidCacheEntry<Integer>> leaderboard = this.factionLeaderboard(type);
            leaderboard.clear();

            int i = 0;

            for(UuidCacheEntry<Integer> entry : newSet) {
                leaderboard.add(entry.copy());

                if(++i >= 10) {
                    break;
                }
            }

            this.events.fireUpdate(type);
        }
    }

    private int factionValue(LeaderboardFactionSnapshot faction, FactionBoardType type) {
        switch(type) {
            case KILLS: return faction.getKills();
            case POINTS: return faction.getPoints();
            case BALANCE: return faction.getBalance();
            case KOTHS_CAPPED: return faction.getKothsCapped();
            default: throw new IllegalArgumentException("Unknown faction leaderboard: " + type);
        }
    }

    @Override
    public void sendLeaderboardMessage(CommandSender sender, LeaderboardType type) {
        this.sendLeaderboardMessage(sender, type.getTitle(), type.getLineFormat(), type.getLeaderboard());
    }

    @Override
    public void sendPlayerLeaderboard(CommandSender sender, PlayerBoardType type) {
        this.sendLeaderboardMessage(sender, this.messages.playerTitle(type), this.messages.playerLineFormat(type),
            this.playerLeaderboard(type));
    }

    private void sendLeaderboardMessage(CommandSender sender, String title, String lineFormat,
                                        NavigableSet<UuidCacheEntry<Integer>> leaderboard) {
        if(leaderboard.isEmpty()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                LeaderboardMessage.LEADERBOARDS_NO_LEADERBOARDS));
            return;
        }

        int index = 1;

        sender.sendMessage(this.messages.message(LeaderboardMessage.LEADERBOARDS_COMMAND_HEADER));
        sender.sendMessage(title);

        for(UuidCacheEntry<Integer> entry : leaderboard) {
            sender.sendMessage(lineFormat
                .replace("<number>", String.valueOf(index))
                .replace("<player>", entry.getName())
                .replace("<value>", String.valueOf(entry.getValue())));

            index++;
        }

        sender.sendMessage(this.messages.message(LeaderboardMessage.LEADERBOARDS_COMMAND_FOOTER));
    }

    @Override
    public void deleteAllLeaderboards() {
        this.playerCacheHolder.clear();
        this.factionCacheHolder.clear();

        this.log.log("- &cDeleted all leaderboards.");
    }
}
