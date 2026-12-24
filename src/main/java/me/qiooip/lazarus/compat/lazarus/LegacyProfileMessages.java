package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.profiles.api.ProfileMessages;

public final class LegacyProfileMessages implements ProfileMessages {

    @Override
    public String userdataFailedToLoad() {
        return Language.USERDATA_FAILED_TO_LOAD;
    }
}
