package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltSotw;

public final class LegacyAutoSmeltSotw implements AutoSmeltSotw {

    @Override
    public boolean isActive() {
        return Lazarus.getInstance().getSotwHandler().isActive();
    }
}
