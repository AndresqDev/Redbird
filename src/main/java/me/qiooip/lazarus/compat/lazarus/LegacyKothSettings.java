package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.koth.api.KothSettings;

import java.util.List;

public final class LegacyKothSettings implements KothSettings {

    @Override
    public int defaultCapTime() {
        return Config.KOTH_DEFAULT_CAP_TIME;
    }

    @Override
    public int cappingMessageInterval() {
        return Config.KOTH_CAPPING_MESSAGE_INTERVAL;
    }

    @Override
    public int nobodyCappingMessageInterval() {
        return Config.KOTH_NOBODY_CAPPING_MESSAGE_INTERVAL;
    }

    @Override
    public long antiSpamMessageDelayMillis() {
        return Config.KOTH_ANTI_SPAM_MESSAGE_DELAY;
    }

    @Override
    public int maxRunningKothsAtSameTime() {
        return Config.KOTH_MAX_RUNNING_KOTHS_AT_THE_SAME_TIME;
    }

    @Override
    public int factionTopKothCap() {
        return Config.FACTION_TOP_KOTH_CAP;
    }

    @Override
    public boolean cappedSignEnabled() {
        return Config.KOTH_CAPPED_SIGN_ENABLED;
    }

    @Override
    public String cappedSignName() {
        return Config.KOTH_CAPPED_SIGN_NAME;
    }

    @Override
    public List<String> cappedSignLore() {
        return Config.KOTH_CAPPED_SIGN_LORE;
    }
}
