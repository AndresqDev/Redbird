package me.qiooip.lazarus.modules.rankannouncer.bukkit;

import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncement;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncements;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerApi;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerMessages;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerPlayers;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerScheduler;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerSettings;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerTask;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

public final class RankAnnouncerService implements RankAnnouncerApi {

    private final RankAnnouncerSettings settings;
    private final RankAnnouncements announcements;
    private final RankAnnouncerScheduler scheduler;
    private final RankAnnouncerPlayers players;
    private final RankAnnouncerMessages messages;
    private final List<RankAnnouncement> rankAnnouncementData;
    private RankAnnouncerTask announcementTask;
    private boolean active;

    public RankAnnouncerService(
        RankAnnouncerSettings settings,
        RankAnnouncements announcements,
        RankAnnouncerScheduler scheduler,
        RankAnnouncerPlayers players,
        RankAnnouncerMessages messages
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.announcements = Objects.requireNonNull(announcements, "announcements");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.players = Objects.requireNonNull(players, "players");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.rankAnnouncementData = new ArrayList<>();
    }

    public void start() {
        if(!this.settings.enabled()) return;

        this.rankAnnouncementData.clear();
        this.rankAnnouncementData.addAll(this.announcements.load());
        this.scheduler.scheduleLater(10L, this::setupAnnouncementTask);
        this.active = true;
    }

    public void stop() {
        if(!this.active) return;

        this.rankAnnouncementData.clear();
        if(this.announcementTask != null) {
            this.announcementTask.cancel();
        }
        this.active = false;
    }

    @Override
    public boolean isActive() {
        return this.active;
    }

    @Override
    public void announceNow() {
        if(!this.active) return;
        this.sendRankAnnouncementMessage();
    }

    private void setupAnnouncementTask() {
        this.announcementTask = this.scheduler.scheduleAsyncTimer(0L,
            this.settings.intervalSeconds() * 20L, this::sendRankAnnouncementMessage);
    }

    private void handlePlayerAnnouncementMessage(Player player,
                                                 Map<String, List<String>> playerNames) {
        this.rankAnnouncementData.forEach(data -> {
            if(player.isOp() || !player.hasPermission(data.permission())) return;

            playerNames.get(data.permission()).add(data.rankPrefix() + player.getName());
        });
    }

    private void sendRankAnnouncementMessage() {
        Map<String, List<String>> playerNames = new LinkedHashMap<>();
        this.rankAnnouncementData.forEach(data ->
            playerNames.put(data.permission(), new ArrayList<>()));

        for(Player player : this.players.onlinePlayers()) {
            this.handlePlayerAnnouncementMessage(player, playerNames);
        }

        StringJoiner joiner = new StringJoiner(this.messages.delimiter());
        playerNames.values().forEach(list -> list.forEach(joiner::add));

        if(joiner.length() != 0) {
            for(String line : this.messages.lines()) {
                this.sendGlobalMessage(line.replace("<donators>", joiner.toString()));
            }
        }
    }

    private void sendGlobalMessage(String message) {
        this.players.onlinePlayers().forEach(player -> player.sendMessage(message));
    }
}
