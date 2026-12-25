package me.qiooip.lazarus.modules.purge.bukkit;

import me.qiooip.lazarus.modules.purge.api.PurgeApi;
import me.qiooip.lazarus.modules.purge.api.PurgeBroadcasts;
import me.qiooip.lazarus.modules.purge.api.PurgeFormatter;
import me.qiooip.lazarus.modules.purge.api.PurgeMessage;
import me.qiooip.lazarus.modules.purge.api.PurgeMessages;
import me.qiooip.lazarus.modules.purge.api.PurgeTimers;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class PurgeService implements PurgeApi {

    private final PurgeMessages messages;
    private final PurgeFormatter formatter;
    private final PurgeTimers timers;
    private final PurgeBroadcasts broadcasts;

    public PurgeService(
        PurgeMessages messages,
        PurgeFormatter formatter,
        PurgeTimers timers,
        PurgeBroadcasts broadcasts
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
    }

    @Override
    public boolean isActive() {
        return this.timers.isPurgeActive();
    }

    @Override
    public void startPrePurgeTask(CommandSender sender, int initialDelay, int purgeDuration) {
        if(this.timers.isPreTaskOrActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                PurgeMessage.PURGE_ALREADY_RUNNING));
            return;
        }

        this.timers.activateInitialDelay(initialDelay, purgeDuration);
        this.broadcasts.sendMessage(this.messages.message(PurgeMessage.PURGE_STARTED)
            .replace("<time>", this.formatter.formatDurationSeconds(initialDelay)));
    }

    @Override
    public void startPurge(int delay) {
        this.timers.activatePurge(delay);
        this.broadcasts.sendMessage(this.messages.message(PurgeMessage.PURGE_BROADCAST_START)
            .replace("<time>", this.formatter.formatDurationSeconds(delay)));
    }

    @Override
    public void stopPurge(CommandSender sender) {
        if(!this.timers.isPreTaskOrActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                PurgeMessage.PURGE_NOT_RUNNING));
            return;
        }

        this.timers.cancel();
        this.broadcasts.sendMessage(this.messages.message(PurgeMessage.PURGE_BROADCAST_STOP));
    }
}
