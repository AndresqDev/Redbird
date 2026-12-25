package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakMessage;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakMessages;

public final class LegacyKillstreakMessages implements KillstreakMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(KillstreakMessage message) {
        switch(message) {
            case KITMAP_KILLSTREAK_ON_DEATH: return Language.KITMAP_KILLSTREAK_ON_DEATH;
            case KITMAP_KILLSTREAK_MESSAGE: return Language.KITMAP_KILLSTREAK_MESSAGE;
            default: throw new IllegalArgumentException("Unknown killstreak message: " + message);
        }
    }
}
