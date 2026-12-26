package me.qiooip.lazarus.modules.lunarclient.api;

import java.util.UUID;

public interface LunarCooldowns {

    void onTimerActivate(UUID uuid, int delay, LunarCooldownType type);

    void onTimerCancel(UUID uuid, LunarCooldownType type);

    void onTimerExpire(UUID uuid, LunarCooldownType type);
}
