package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersCustomSnapshot;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersTask;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

public class CustomTimerCore extends TimerCore {

    private final TimersExecutor executor;
    private final TimersFormatting formatting;
    private final TimersMessages messages;
    private final TimersBroadcasts broadcasts;
    private final List<CustomTimerData> customTimers;

    public CustomTimerCore(
        TimersExecutor executor,
        TimersFormatting formatting,
        TimersMessages messages,
        TimersBroadcasts broadcasts
    ) {
        super("Custom", 0, false);
        this.executor = executor;
        this.formatting = formatting;
        this.messages = messages;
        this.broadcasts = broadcasts;
        this.customTimers = new ArrayList<>();
    }

    @Override
    public void disable() {
        this.customTimers.forEach(CustomTimerData::cancel);
        this.customTimers.clear();
    }

    public void activate(CommandSender sender, String[] args, int duration) {
        StringJoiner joiner = new StringJoiner(" ");

        for(int i = 2; i < args.length - 1; i++) {
            joiner.add(args[i]);
        }

        String placeholder = this.formatting.translateColors(joiner.toString());

        TimersTask timer = this.scheduleExpiry(args[1], duration);
        CustomTimerData customTimer = new CustomTimerData(args[1], placeholder + " ", timer);

        this.customTimers.add(customTimer);

        String timerName = placeholder.replace(":", "");

        this.broadcasts.send(this.messages.prefix() + this.messages.customTimerStarted()
            .replace("<timerName>", timerName)
            .replace("<player>", sender.getName()));
    }

    public boolean cancel(CommandSender sender, String name) {
        CustomTimerData timerData = this.removeByName(name, true);
        if(timerData == null) return false;

        String timerName = this.formatting.translateColors(timerData.placeholder).replace(": ", "");

        this.broadcasts.send(this.messages.prefix() + this.messages.customTimerStopped()
            .replace("<timerName>", timerName)
            .replace("<player>", sender.getName()));

        return true;
    }

    public void listActiveTimers(CommandSender sender) {
        this.messages.customTimerListHeader().forEach(sender::sendMessage);

        for(int i = 0; i < this.customTimers.size(); i++) {
            CustomTimerData timer = this.customTimers.get(i);

            sender.sendMessage(this.messages.customTimerListFormat()
                .replace("<id>", String.valueOf(i + 1))
                .replace("<timerName>", timer.name)
                .replace("<placeholder>", this.formatting.translateColors(timer.getPlaceholder())));
        }

        this.messages.customTimerListFooter().forEach(sender::sendMessage);
    }

    public List<TimersCustomSnapshot> snapshots() {
        List<TimersCustomSnapshot> snapshots = new ArrayList<>();

        for(CustomTimerData timer : this.customTimers) {
            snapshots.add(new TimersCustomSnapshot(timer.name, timer.getPlaceholder(), timer.getDynamicTimeLeft()));
        }

        return snapshots;
    }

    private CustomTimerData getByName(String name) {
        return this.customTimers.stream().filter(timer -> timer.name.equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    private CustomTimerData removeByName(String name, boolean cancel) {
        CustomTimerData timerData = this.getByName(name);
        if(timerData == null) return null;

        if(cancel) {
            timerData.cancel();
        }

        this.customTimers.remove(timerData);
        return timerData;
    }

    private TimersTask scheduleExpiry(String name, int delay) {
        return this.executor.schedule(() -> {
            try {
                this.removeByName(name, false);
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }

    private final class CustomTimerData {

        private final String name;
        private final String placeholder;
        private final TimersTask timer;

        private CustomTimerData(String name, String placeholder, TimersTask timer) {
            this.name = name;
            this.placeholder = placeholder;
            this.timer = timer;
        }

        private void cancel() {
            this.timer.cancel(true);
        }

        private String getPlaceholder() {
            return this.placeholder;
        }

        private String getDynamicTimeLeft() {
            long remaining = this.timer.getDelay(TimeUnit.MILLISECONDS);

            if(remaining < 3600000L) {
                return CustomTimerCore.this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_MINUTES);
            } else {
                return CustomTimerCore.this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_HOURS);
            }
        }
    }
}
