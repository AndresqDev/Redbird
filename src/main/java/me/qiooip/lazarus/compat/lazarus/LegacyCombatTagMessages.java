package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.combattag.api.CombatTagMessage;
import me.qiooip.lazarus.modules.combattag.api.CombatTagMessages;

public final class LegacyCombatTagMessages implements CombatTagMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(CombatTagMessage message) {
        switch(message) {
            case COMBAT_TAG_COMMAND_DENY: return Language.COMBAT_TAG_COMMAND_DENY;
            case COMBAT_TAG_BLOCK_BREAK_DENY: return Language.COMBAT_TAG_BLOCK_BREAK_DENY;
            case COMBAT_TAG_BLOCK_PLACE_DENY: return Language.COMBAT_TAG_BLOCK_PLACE_DENY;
            case COMBAT_TAG_END_PORTAL_TELEPORT_DENY: return Language.COMBAT_TAG_END_PORTAL_TELEPORT_DENY;
            case COMBAT_TAG_ENDERCHEST_DENY: return Language.COMBAT_TAG_ENDERCHEST_DENY;
            default: throw new IllegalArgumentException("Unknown combat tag message: " + message);
        }
    }
}
