package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapMessage;
import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapMessages;

public final class LegacyNetherPortalTrapMessages implements NetherPortalTrapMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(NetherPortalTrapMessage message) {
        switch(message) {
            case NETHER_PORTAL_TRAP_FIX: return Language.NETHER_PORTAL_TRAP_FIX;
            default: throw new IllegalArgumentException("Unknown nether portal trap message: " + message);
        }
    }
}
