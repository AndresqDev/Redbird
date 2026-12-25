package me.qiooip.lazarus.modules.crowbar.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyCrowbarMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyCrowbarMessagesTest {

    private static final Map<CrowbarMessage, String> FIELDS = new HashMap<>();

    static {
        FIELDS.put(CrowbarMessage.COMMANDS_NO_PERMISSION, "COMMANDS_NO_PERMISSION");
        FIELDS.put(CrowbarMessage.COMMANDS_PLAYER_NOT_ONLINE, "COMMANDS_PLAYER_NOT_ONLINE");
        FIELDS.put(CrowbarMessage.CROWBAR_COMMAND_USAGE, "CROWBAR_COMMAND_USAGE");
        FIELDS.put(CrowbarMessage.CROWBAR_ZERO_USAGES_SPAWNERS, "CROWBAR_ZERO_USAGES_SPAWNERS");
        FIELDS.put(CrowbarMessage.CROWBAR_ZERO_USAGES_PORTALS, "CROWBAR_ZERO_USAGES_PORTALS");
        FIELDS.put(CrowbarMessage.CROWBAR_DENY_USAGE_NETHER, "CROWBAR_DENY_USAGE_NETHER");
        FIELDS.put(CrowbarMessage.CROWBAR_DENY_USAGE_END, "CROWBAR_DENY_USAGE_END");
        FIELDS.put(CrowbarMessage.CROWBAR_DENY_USAGE_WARZONE, "CROWBAR_DENY_USAGE_WARZONE");
        FIELDS.put(CrowbarMessage.CROWBAR_GAVE, "CROWBAR_GAVE");
        FIELDS.put(CrowbarMessage.CROWBAR_RECEIVED, "CROWBAR_RECEIVED");
        FIELDS.put(CrowbarMessage.FACTIONS_PROTECTION_DENY_INTERACT, "FACTIONS_PROTECTION_DENY_INTERACT");
    }

    @Test
    void prefixesAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        String oldFactionPrefix = Language.FACTION_PREFIX;
        try {
            Language.PREFIX = "LP";
            Language.FACTION_PREFIX = "FP";
            for(Map.Entry<CrowbarMessage, String> entry : FIELDS.entrySet()) {
                Field field = Language.class.getField(entry.getValue());
                oldValues.put(entry.getValue(), field.get(null));
                field.set(null, "V:" + entry.getKey().name());
            }
            LegacyCrowbarMessages messages = new LegacyCrowbarMessages();
            assertEquals("LP", messages.prefix());
            assertEquals("FP", messages.factionPrefix());
            for(CrowbarMessage message : CrowbarMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.FACTION_PREFIX = "FP2";
            Language.class.getField("CROWBAR_GAVE").set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("FP2", messages.factionPrefix());
            assertEquals("UPDATED", messages.message(CrowbarMessage.CROWBAR_GAVE));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.FACTION_PREFIX = oldFactionPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
