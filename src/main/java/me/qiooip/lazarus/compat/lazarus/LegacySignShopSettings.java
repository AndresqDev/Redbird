package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.economy.api.SignShopSettings;

import java.util.List;

public final class LegacySignShopSettings implements SignShopSettings {

    @Override
    public List<String> buySignLines() {
        return Config.BUY_SIGN_LINES;
    }

    @Override
    public List<String> sellSignLines() {
        return Config.SELL_SIGN_LINES;
    }
}
