package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.scoreboard.task.ScoreboardUpdater;

public final class FakeScoreboardUpdater implements ScoreboardUpdater {

    public boolean cancelled;
    public boolean ran;

    @Override
    public void run() {
        this.ran = true;
    }

    @Override
    public void cancel() {
        this.cancelled = true;
    }
}
