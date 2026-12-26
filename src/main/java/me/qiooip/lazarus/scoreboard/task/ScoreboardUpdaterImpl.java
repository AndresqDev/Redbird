package me.qiooip.lazarus.scoreboard.task;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayWiring;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;

public class ScoreboardUpdaterImpl implements ScoreboardUpdater {

    private final ScoreboardUpdater delegate;

    public ScoreboardUpdaterImpl(Lazarus instance, ScoreboardManager manager) {
        this.delegate = LegacyDisplayWiring.createScoreboardUpdater(manager);
    }

    @Override
    public void run() {
        this.delegate.run();
    }

    @Override
    public void cancel() {
        this.delegate.cancel();
    }
}
