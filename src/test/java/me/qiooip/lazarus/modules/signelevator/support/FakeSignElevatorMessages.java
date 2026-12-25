package me.qiooip.lazarus.modules.signelevator.support;

import me.qiooip.lazarus.modules.signelevator.api.SignElevatorMessage;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeSignElevatorMessages implements SignElevatorMessages {

    public String prefix = "P";
    public final Map<SignElevatorMessage, String> messages = new EnumMap<>(SignElevatorMessage.class);

    public FakeSignElevatorMessages() {
        for(SignElevatorMessage message : SignElevatorMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeSignElevatorMessages put(SignElevatorMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(SignElevatorMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
