package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.king.api.KingSettings;

public final class LegacyKingSettings implements KingSettings {

    @Override
    public boolean denyItemDrop() {
        return Config.KILL_THE_KING_DENY_ITEM_DROP;
    }
}
