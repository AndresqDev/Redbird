package me.qiooip.lazarus.modules.reboot.bukkit;

import me.qiooip.lazarus.modules.reboot.api.RebootApi;
import me.qiooip.lazarus.modules.reboot.api.RebootBroadcasts;
import me.qiooip.lazarus.modules.reboot.api.RebootMessages;
import me.qiooip.lazarus.modules.reboot.api.RebootScheduler;
import me.qiooip.lazarus.modules.reboot.api.RebootServer;
import me.qiooip.lazarus.modules.reboot.api.RebootTaskHandle;
import me.qiooip.lazarus.modules.reboot.api.RebootTime;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class RebootService implements RebootApi {

    private final RebootMessages messages;
    private final RebootTime time;
    private final RebootBroadcasts broadcasts;
    private final RebootScheduler scheduler;
    private final RebootServer server;
    private RebootRun current;

    public RebootService(
        RebootMessages messages,
        RebootTime time,
        RebootBroadcasts broadcasts,
        RebootScheduler scheduler,
        RebootServer server
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.time = Objects.requireNonNull(time, "time");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    public boolean isRebooting() {
        return this.current != null;
    }

    @Override
    public void startReboot(int time) {
        this.current = new RebootRun(time);
    }

    @Override
    public void cancelReboot() {
        this.current.cancel();
        this.current = null;
        for(String line : this.messages.canceled()) {
            this.broadcasts.send(line);
        }
    }

    @Override
    public String getScoreboardEntry() {
        return this.time.formatScoreboard(this.current.seconds);
    }

    private final class RebootRun {

        private int seconds;
        private RebootTaskHandle handle;

        private RebootRun(int seconds) {
            this.seconds = seconds;
            this.broadcast();
            this.handle = RebootService.this.scheduler.scheduleAsync(0L, 20L, this::tick);
        }

        private void broadcast() {
            for(String line : RebootService.this.messages.broadcast()) {
                RebootService.this.broadcasts.send(line.replace("<time>",
                    RebootService.this.time.formatDurationWords(this.seconds * 1000L)));
            }
        }

        private void tick() {
            if(--this.seconds <= 0) {
                this.handle.cancel();
                RebootService.this.scheduler.runSync(() -> {
                    this.kickOnlinePlayers();
                    RebootService.this.server.setupRestartScript();
                });
                RebootService.this.scheduler.runSyncLater(
                    RebootService.this.server::shutdown, 20L);
                return;
            }

            if(this.seconds <= 10 || this.seconds == 15 || this.seconds == 30
                || this.seconds == 45 || this.seconds % 60 == 0) {
                this.broadcast();
            }
        }

        private void kickOnlinePlayers() {
            String kickReason = RebootService.this.messages.kickMessage();
            for(Player player : RebootService.this.server.onlinePlayers()) {
                RebootService.this.server.kick(player, kickReason);
            }
        }

        private void cancel() {
            this.handle.cancel();
        }
    }
}
