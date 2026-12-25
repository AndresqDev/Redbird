package me.qiooip.lazarus.modules.potionlimiter.support;

import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakePotionLimiterScheduler implements PotionLimiterScheduler {

    public final List<Runnable> syncActions = new ArrayList<>();

    @Override
    public void runSync(Runnable action) {
        this.syncActions.add(action);
    }

    public void runAllSync() {
        List<Runnable> actions = new ArrayList<>(this.syncActions);
        this.syncActions.clear();
        for(Runnable action : actions) {
            action.run();
        }
    }
}
