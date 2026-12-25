package me.qiooip.lazarus.modules.reboot.support;

import me.qiooip.lazarus.modules.reboot.api.RebootTime;

public final class FakeRebootTime implements RebootTime {

    public int parseCalls;
    public String lastParsed;
    public int parsedSeconds;
    public boolean invalid;

    @Override
    public int parseSeconds(String value) {
        this.parseCalls++;
        this.lastParsed = value;
        return this.invalid ? -1 : this.parsedSeconds;
    }

    @Override
    public String formatDurationWords(long millis) {
        return "D" + millis;
    }

    @Override
    public String formatScoreboard(int seconds) {
        return "S" + seconds;
    }
}
