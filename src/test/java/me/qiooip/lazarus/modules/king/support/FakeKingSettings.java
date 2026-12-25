package me.qiooip.lazarus.modules.king.support;

import me.qiooip.lazarus.modules.king.api.KingSettings;

public final class FakeKingSettings implements KingSettings {

    public boolean denyItemDrop = true;

    @Override
    public boolean denyItemDrop() {
        return this.denyItemDrop;
    }
}
