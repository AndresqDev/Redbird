package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.economy.api.SignShopMessage;
import me.qiooip.lazarus.modules.economy.api.SignShopMessages;

public final class LegacySignShopMessages implements SignShopMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(SignShopMessage message) {
        switch(message) {
            case INVALID_MATERIAL: return Language.ECONOMY_SIGNS_INVALID_MATERIAL;
            case INVALID_AMOUNT: return Language.ECONOMY_SIGNS_INVALID_AMOUNT;
            case INVALID_PRICE: return Language.ECONOMY_SIGNS_INVALID_PRICE;
            case CANNOT_AFFORD: return Language.ECONOMY_SIGNS_CANNOT_AFFORD;
            case NOT_CARRYING: return Language.ECONOMY_SIGNS_NOT_CARRYING;
            case NO_SPACE: return Language.ECONOMY_SIGNS_NO_SPACE;
            case BOUGHT: return Language.ECONOMY_SIGNS_BOUGHT;
            case SOLD: return Language.ECONOMY_SIGNS_SOLD;
            default: throw new IllegalArgumentException("Unknown sign shop message: " + message);
        }
    }
}
