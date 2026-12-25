package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.eotw.api.EotwDeathbans;

public final class LegacyEotwDeathbans implements EotwDeathbans {

    @Override
    public void clearDeathbans() {
        Lazarus.getInstance().getDeathbanManager().deleteAllDeathbans(false);
    }
}
