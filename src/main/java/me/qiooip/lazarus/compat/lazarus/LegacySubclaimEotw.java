package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimEotw;

public final class LegacySubclaimEotw implements SubclaimEotw {

    @Override
    public boolean isActive() {
        return Lazarus.getInstance().getEotwHandler().isActive();
    }
}
