package me.qiooip.lazarus.modules.rankannouncer;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncements;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerApi;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerMessages;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerPlayers;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerScheduler;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerSettings;
import me.qiooip.lazarus.modules.rankannouncer.bukkit.RankAnnouncerService;

public final class RankAnnouncerModule implements Module, RankAnnouncerApi {

    private final RankAnnouncerService service;

    public RankAnnouncerModule(
        RankAnnouncerSettings settings,
        RankAnnouncements announcements,
        RankAnnouncerScheduler scheduler,
        RankAnnouncerPlayers players,
        RankAnnouncerMessages messages
    ) {
        this.service = new RankAnnouncerService(settings, announcements, scheduler, players,
            messages);
    }

    @Override
    public String name() {
        return "rankannouncer";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public boolean isActive() {
        return this.service.isActive();
    }

    @Override
    public void announceNow() {
        this.service.announceNow();
    }
}
