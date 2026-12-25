package me.qiooip.lazarus.modules.eotw.support;

import me.qiooip.lazarus.modules.eotw.api.EotwMessages;

import java.util.Arrays;
import java.util.List;

public final class FakeEotwMessages implements EotwMessages {

    public String prefix = "P";
    public String kitPrefix = "K";
    public String alreadyRunning = "ALREADY";
    public String noEotwKoth = "NO_KOTH";
    public String broadcastStart = "START";
    public String notRunning = "NOT_RUNNING";
    public String broadcastStop = "STOP";
    public String pvpTimerDisabled = "PVP_OFF";
    public String noPermission = "NO_PERM";
    public String consoleOnly = "CONSOLE";
    public String invalidDuration = "INVALID";
    public List<String> usage = Arrays.asList("u1", "u2");

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String kitPrefix() {
        return this.kitPrefix;
    }

    @Override
    public String alreadyRunning() {
        return this.alreadyRunning;
    }

    @Override
    public String noEotwKoth() {
        return this.noEotwKoth;
    }

    @Override
    public String timerStarted(int delay) {
        return "TIMER:" + delay;
    }

    @Override
    public String broadcastStart() {
        return this.broadcastStart;
    }

    @Override
    public String notRunning() {
        return this.notRunning;
    }

    @Override
    public String broadcastStop() {
        return this.broadcastStop;
    }

    @Override
    public String pvpTimerDisabled() {
        return this.pvpTimerDisabled;
    }

    @Override
    public String noPermission() {
        return this.noPermission;
    }

    @Override
    public String consoleOnly() {
        return this.consoleOnly;
    }

    @Override
    public String invalidDuration() {
        return this.invalidDuration;
    }

    @Override
    public List<String> usage() {
        return this.usage;
    }
}
