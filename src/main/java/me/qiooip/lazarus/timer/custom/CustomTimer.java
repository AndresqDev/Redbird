package me.qiooip.lazarus.timer.custom;

import me.qiooip.lazarus.modules.timers.api.TimersCustomSnapshot;
import me.qiooip.lazarus.modules.timers.engine.CustomTimerCore;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.timer.Timer;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledFuture;

public class CustomTimer extends Timer {

    private final CustomTimerCore customCore;

    public CustomTimer(CustomTimerCore core) {
        super(core);
        this.customCore = core;
    }

    @Override
    public void disable() {
        this.customCore.disable();
    }

    public void activate(CommandSender sender, String[] args, int duration) {
        this.customCore.activate(sender, args, duration);
    }

    public boolean cancel(CommandSender sender, String name) {
        return this.customCore.cancel(sender, name);
    }

    public void handleScoreboardUpdate(PlayerScoreboard scoreboard) {
        for(TimersCustomSnapshot snapshot : this.customCore.snapshots()) {
            scoreboard.add(snapshot.placeholder(), snapshot.dynamicTimeLeft());
        }
    }

    public void listActiveTimers(CommandSender sender) {
        this.customCore.listActiveTimers(sender);
    }

    public List<CustomTimerData> getCustomTimers() {
        List<CustomTimerData> timers = new ArrayList<>();

        for(TimersCustomSnapshot snapshot : this.customCore.snapshots()) {
            timers.add(new CustomTimerData(snapshot.name(), snapshot.placeholder(), snapshot.dynamicTimeLeft()));
        }

        return timers;
    }

    public static class CustomTimerData {

        private String name;
        private final String placeholder;
        private final ScheduledFuture<?> timer;
        private final String dynamicTimeLeft;

        public CustomTimerData(String name, String placeholder, String dynamicTimeLeft) {
            this.name = name;
            this.placeholder = placeholder;
            this.timer = null;
            this.dynamicTimeLeft = dynamicTimeLeft;
        }

        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getPlaceholder() {
            return this.placeholder;
        }

        public ScheduledFuture<?> getTimer() {
            return this.timer;
        }

        public void cancel() {
        }

        public String getDynamicTimeLeft() {
            return this.dynamicTimeLeft;
        }
    }
}
