package me.qiooip.lazarus.modules.minecartelevator.support;

import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeMinecartElevatorScheduler implements MinecartElevatorScheduler {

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
