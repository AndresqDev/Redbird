package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.stattrak.api.StattrakSettings;

import java.util.List;

public final class LegacyStattrakSettings implements StattrakSettings {

    @Override
    public boolean enabled() {
        return Config.STATTRAK_ENABLED;
    }

    @Override
    public String killsFormat() {
        return Config.STATTRAK_KILLS_FORMAT;
    }

    @Override
    public String killString() {
        return Config.STATTRAK_KILL_STRING;
    }

    @Override
    public List<String> trackingItems() {
        return Config.STATTRAK_TRACKING_ITEMS;
    }
}
