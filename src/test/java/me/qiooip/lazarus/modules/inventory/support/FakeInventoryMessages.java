package me.qiooip.lazarus.modules.inventory.support;

import me.qiooip.lazarus.modules.inventory.api.InventoryMessage;
import me.qiooip.lazarus.modules.inventory.api.InventoryMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeInventoryMessages implements InventoryMessages {

    public String prefix = "P";
    public final Map<InventoryMessage, String> messages = new EnumMap<>(InventoryMessage.class);

    public FakeInventoryMessages() {
        for(InventoryMessage message : InventoryMessage.values()) {
            this.messages.put(message, message.name());
        }
        this.put(InventoryMessage.COMMANDS_PLAYER_NOT_ONLINE, "OFFLINE <player>");
        this.put(InventoryMessage.FILL_BOTTLE_FILLED, "FILLED <amount>");
    }

    public FakeInventoryMessages put(InventoryMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(InventoryMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
