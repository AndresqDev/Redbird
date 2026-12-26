package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldowns;
import me.qiooip.lazarus.modules.lunarclient.api.LunarTimers;

public final class FakeLunarTimers implements LunarTimers {

    public LunarCooldowns bound;
    public int bindCalls;

    @Override
    public void bind(LunarCooldowns cooldowns) {
        this.bindCalls++;
        this.bound = cooldowns;
    }
}
