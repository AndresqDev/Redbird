package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.mobstack.api.MobStackLoggers;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.entity.Entity;

public final class LegacyMobStackLoggers implements MobStackLoggers {

    @Override
    public boolean isCombatLogger(Entity entity) {
        return NmsUtils.getInstance().isCombatLogger(entity);
    }
}
