package me.qiooip.lazarus.modules.messaging.support;

import me.qiooip.lazarus.modules.messaging.api.MessagingMessage;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeMessagingMessages implements MessagingMessages {

    public String prefix = "P";
    public final Map<MessagingMessage, String> messages = new EnumMap<>(MessagingMessage.class);

    public FakeMessagingMessages() {
        this.put(MessagingMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(MessagingMessage.COMMANDS_FOR_PLAYERS_ONLY, "PLAYERS_ONLY");
        this.put(MessagingMessage.COMMANDS_PLAYER_NOT_ONLINE, "OFFLINE <player>");
        this.put(MessagingMessage.MESSAGE_USAGE, "MSG_USAGE");
        this.put(MessagingMessage.MESSAGE_SEND_FORMAT, "TO <rankPrefix><player>: ");
        this.put(MessagingMessage.MESSAGE_RECEIVE_FORMAT, "FROM <rankPrefix><player>: ");
        this.put(MessagingMessage.MESSAGE_MESSAGES_DISABLED, "DISABLED <player>");
        this.put(MessagingMessage.REPLY_USAGE, "REPLY_USAGE");
        this.put(MessagingMessage.REPLY_NOBODY_TO_REPLY, "NOBODY");
        this.put(MessagingMessage.SOCIAL_SPY_ENABLED, "SPY_ON");
        this.put(MessagingMessage.SOCIAL_SPY_DISABLED, "SPY_OFF");
        this.put(MessagingMessage.SOCIAL_SPY_MESSAGE_FORMAT, "SPY <sender> <target> <message>");
        this.put(MessagingMessage.TOGGLE_MESSAGES_TOGGLED_ON, "MSG_ON");
        this.put(MessagingMessage.TOGGLE_MESSAGES_TOGGLED_OFF, "MSG_OFF");
        this.put(MessagingMessage.TOGGLE_SOUNDS_TOGGLED_ON, "SOUND_ON");
        this.put(MessagingMessage.TOGGLE_SOUNDS_TOGGLED_OFF, "SOUND_OFF");
    }

    public FakeMessagingMessages put(MessagingMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(MessagingMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
