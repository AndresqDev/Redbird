package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtEotw;

public final class LegacyPvpProtEotw implements PvpProtEotw {

    @Override
    public boolean isActive() {
        return Lazarus.getInstance().getEotwHandler().isActive();
    }
}
