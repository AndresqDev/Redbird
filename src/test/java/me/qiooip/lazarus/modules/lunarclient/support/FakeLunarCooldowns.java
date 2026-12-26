package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownType;
import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldowns;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class FakeLunarCooldowns implements LunarCooldowns {

    public final List<Call> calls = new ArrayList<>();

    @Override
    public void onTimerActivate(UUID uuid, int delay, LunarCooldownType type) {
        this.calls.add(new Call("activate", uuid, delay, type));
    }

    @Override
    public void onTimerCancel(UUID uuid, LunarCooldownType type) {
        this.calls.add(new Call("cancel", uuid, 0, type));
    }

    @Override
    public void onTimerExpire(UUID uuid, LunarCooldownType type) {
        this.calls.add(new Call("expire", uuid, 0, type));
    }

    public static final class Call {

        public final String action;
        public final UUID uuid;
        public final int delay;
        public final LunarCooldownType type;

        private Call(String action, UUID uuid, int delay, LunarCooldownType type) {
            this.action = action;
            this.uuid = uuid;
            this.delay = delay;
            this.type = type;
        }
    }
}
