package me.qiooip.lazarus.modules.koth.support;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.modules.koth.api.KothFormatter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeKothFormatter implements KothFormatter {

    public final List<RunningKoth> runningCalls = new ArrayList<>();
    public final List<KothData> kothCalls = new ArrayList<>();
    public final List<String> runningMessages = new ArrayList<>();
    public final Map<String, Integer> parsedSeconds = new HashMap<>();
    public String durationPrefix = "D";

    @Override
    public String formatRunning(RunningKoth koth, String message) {
        this.runningCalls.add(koth);
        this.runningMessages.add(message);
        return message.replace("<koth>", koth.getKothData().getName());
    }

    @Override
    public String formatKoth(KothData koth, String message) {
        this.kothCalls.add(koth);
        return message.replace("<koth>", koth.getName());
    }

    @Override
    public String formatDuration(int seconds) {
        return this.durationPrefix + seconds;
    }

    @Override
    public int parseSeconds(String value) {
        Integer parsed = this.parsedSeconds.get(value);
        if(parsed != null) {
            return parsed;
        }
        try {
            return Math.abs(Integer.parseInt(value));
        } catch(NumberFormatException error) {
            return -1;
        }
    }

    @Override
    public boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch(NumberFormatException error) {
            return false;
        }
    }
}
