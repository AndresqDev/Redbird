package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.modules.economy.api.SignShopMessage;
import me.qiooip.lazarus.modules.economy.api.SignShopMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeSignShopMessages implements SignShopMessages {

    private String prefix = "P";
    private final Map<SignShopMessage, String> messages = new EnumMap<>(SignShopMessage.class);

    public FakeSignShopMessages() {
        this.messages.put(SignShopMessage.INVALID_MATERIAL, "invalid-material");
        this.messages.put(SignShopMessage.INVALID_AMOUNT, "invalid-amount");
        this.messages.put(SignShopMessage.INVALID_PRICE, "invalid-price");
        this.messages.put(SignShopMessage.CANNOT_AFFORD, "cannot-afford");
        this.messages.put(SignShopMessage.NOT_CARRYING, "not-carrying");
        this.messages.put(SignShopMessage.NO_SPACE, "no-space");
        this.messages.put(SignShopMessage.BOUGHT, "bought");
        this.messages.put(SignShopMessage.SOLD, "sold");
    }

    public void prefix(String prefix) {
        this.prefix = prefix;
    }

    public void put(SignShopMessage message, String value) {
        this.messages.put(message, value);
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(SignShopMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
