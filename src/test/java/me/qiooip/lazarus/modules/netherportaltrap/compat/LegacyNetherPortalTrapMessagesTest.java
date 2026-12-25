package me.qiooip.lazarus.modules.netherportaltrap.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyNetherPortalTrapMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyNetherPortalTrapMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(NetherPortalTrapMessage message : NetherPortalTrapMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyNetherPortalTrapMessages messages = new LegacyNetherPortalTrapMessages();
            assertEquals("LP", messages.prefix());
            for(NetherPortalTrapMessage message : NetherPortalTrapMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(NetherPortalTrapMessage.NETHER_PORTAL_TRAP_FIX.name())
                .set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(NetherPortalTrapMessage.NETHER_PORTAL_TRAP_FIX));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
