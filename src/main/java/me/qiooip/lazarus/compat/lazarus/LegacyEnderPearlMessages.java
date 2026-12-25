package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlMessages;

public final class LegacyEnderPearlMessages implements EnderPearlMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String denyMessage(String seconds) {
        return Language.ENDERPEARL_DENY_MESSAGE.replace("<seconds>", seconds);
    }
}
