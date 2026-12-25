package me.qiooip.lazarus.modules.eotw.support;

import me.qiooip.lazarus.modules.eotw.api.EotwScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeEotwScheduler implements EotwScheduler {

    public final List<Runnable> actions = new ArrayList<>();

    @Override
    public void runSync(Runnable action) {
        this.actions.add(action);
    }

    public void runAll() {
        while(!this.actions.isEmpty()) {
            this.actions.remove(0).run();
        }
    }
}
