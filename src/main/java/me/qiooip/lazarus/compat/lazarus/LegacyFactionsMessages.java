package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.factions.api.FactionsMessages;

public final class LegacyFactionsMessages implements FactionsMessages {

    @Override
    public String factionPrefix() {
        return Language.FACTION_PREFIX;
    }

    @Override
    public String createCooldown() {
        return Language.FACTIONS_CREATE_COOLDOWN;
    }

    @Override
    public String renameCooldown() {
        return Language.FACTIONS_RENAME_COOLDOWN;
    }

    @Override
    public String chatSpyEnabled() {
        return Language.FACTIONS_CHATSPY_ENABLED;
    }

    @Override
    public String chatSpyDisabled() {
        return Language.FACTIONS_CHATSPY_DISABLED;
    }

    @Override
    public String chatSpyFormat() {
        return Language.FACTIONS_CHATSPY_FORMAT;
    }

    @Override
    public String memberOnline() {
        return Language.FACTIONS_MEMBER_ONLINE;
    }

    @Override
    public String memberOffline() {
        return Language.FACTIONS_MEMBER_OFFLINE;
    }
}
