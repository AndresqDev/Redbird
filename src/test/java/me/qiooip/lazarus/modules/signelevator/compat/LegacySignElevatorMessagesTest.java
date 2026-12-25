package me.qiooip.lazarus.modules.signelevator.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySignElevatorMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacySignElevatorMessagesTest {

    private static final Map<SignElevatorMessage, String> FIELDS = new HashMap<>();

    static {
        FIELDS.put(SignElevatorMessage.CREATED, "SIGN_ELEVATOR_CREATED");
        FIELDS.put(SignElevatorMessage.DESTROYED, "SIGN_ELEVATOR_DESTROYED");
        FIELDS.put(SignElevatorMessage.NO_VALID_LOCATION, "SIGN_ELEVATOR_NO_VALID_LOCATION");
        FIELDS.put(SignElevatorMessage.OWN_CLAIM_ONLY, "MINECART_ELEVATOR_OWN_CLAIM_ONLY");
        FIELDS.put(SignElevatorMessage.DENY_COMBAT, "MINECART_ELEVATOR_DENY_COMBAT");
    }

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(Map.Entry<SignElevatorMessage, String> entry : FIELDS.entrySet()) {
                Field field = Language.class.getField(entry.getValue());
                oldValues.put(entry.getValue(), field.get(null));
                field.set(null, "V:" + entry.getKey().name());
            }
            LegacySignElevatorMessages messages = new LegacySignElevatorMessages();
            assertEquals("LP", messages.prefix());
            for(SignElevatorMessage message : SignElevatorMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField("MINECART_ELEVATOR_DENY_COMBAT").set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(SignElevatorMessage.DENY_COMBAT));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
