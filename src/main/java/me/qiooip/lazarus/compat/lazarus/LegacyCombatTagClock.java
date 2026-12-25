package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.combattag.api.CombatTagClock;

public final class LegacyCombatTagClock implements CombatTagClock {

    @Override
    public long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}
