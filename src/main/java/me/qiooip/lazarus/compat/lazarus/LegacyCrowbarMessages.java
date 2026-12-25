package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessage;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessages;

public final class LegacyCrowbarMessages implements CrowbarMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String factionPrefix() {
        return Language.FACTION_PREFIX;
    }

    @Override
    public String message(CrowbarMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            case CROWBAR_COMMAND_USAGE: return Language.CROWBAR_COMMAND_USAGE;
            case CROWBAR_ZERO_USAGES_SPAWNERS: return Language.CROWBAR_ZERO_USAGES_SPAWNERS;
            case CROWBAR_ZERO_USAGES_PORTALS: return Language.CROWBAR_ZERO_USAGES_PORTALS;
            case CROWBAR_DENY_USAGE_NETHER: return Language.CROWBAR_DENY_USAGE_NETHER;
            case CROWBAR_DENY_USAGE_END: return Language.CROWBAR_DENY_USAGE_END;
            case CROWBAR_DENY_USAGE_WARZONE: return Language.CROWBAR_DENY_USAGE_WARZONE;
            case CROWBAR_GAVE: return Language.CROWBAR_GAVE;
            case CROWBAR_RECEIVED: return Language.CROWBAR_RECEIVED;
            case FACTIONS_PROTECTION_DENY_INTERACT: return Language.FACTIONS_PROTECTION_DENY_INTERACT;
            default: throw new IllegalArgumentException("Unknown crowbar message: " + message);
        }
    }
}
