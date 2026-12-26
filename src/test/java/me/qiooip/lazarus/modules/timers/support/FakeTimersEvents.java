package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public final class FakeTimersEvents implements TimersEvents {

    public boolean cancelActivations;
    public boolean throwOnExpire;
    public Consumer<UuidTimer> onExpire;
    public final List<String> order = new ArrayList<>();
    public final List<UuidTimerDelay> activations = new ArrayList<>();
    public final List<UuidTimer> cancels = new ArrayList<>();
    public final List<UuidTimer> expires = new ArrayList<>();

    @Override
    public boolean activate(UUID uuid, String timerName, int delay) {
        UuidTimerDelay activation = new UuidTimerDelay(uuid, timerName, delay);
        this.activations.add(activation);
        this.order.add("activate:" + timerName + ":" + uuid + ":" + delay);
        return this.cancelActivations;
    }

    @Override
    public void cancel(UUID uuid, String timerName) {
        UuidTimer cancel = new UuidTimer(uuid, timerName);
        this.cancels.add(cancel);
        this.order.add("cancel:" + timerName + ":" + uuid);
    }

    @Override
    public void expire(UUID uuid, String timerName) {
        UuidTimer expire = new UuidTimer(uuid, timerName);
        this.expires.add(expire);
        this.order.add("expire:" + timerName + ":" + uuid);
        if(this.onExpire != null) {
            this.onExpire.accept(expire);
        }
        if(this.throwOnExpire) {
            throw new IllegalStateException("expire");
        }
    }

    public static final class UuidTimerDelay {

        public final UUID uuid;
        public final String timerName;
        public final int delay;

        private UuidTimerDelay(UUID uuid, String timerName, int delay) {
            this.uuid = uuid;
            this.timerName = timerName;
            this.delay = delay;
        }
    }

    public static final class UuidTimer {

        public final UUID uuid;
        public final String timerName;

        private UuidTimer(UUID uuid, String timerName) {
            this.uuid = uuid;
            this.timerName = timerName;
        }
    }
}
