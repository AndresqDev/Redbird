package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsMessages;
import me.qiooip.lazarus.config.Language;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyTopCommandsMessagesTest {

    @Test
    void allMessagesReadLiveLanguageFields() throws Exception {
        Map<String, String> stringMethods = new LinkedHashMap<>();
        stringMethods.put("prefix", "PREFIX");
        stringMethods.put("factionPrefix", "FACTION_PREFIX");
        stringMethods.put("commandsForPlayersOnly", "COMMANDS_FOR_PLAYERS_ONLY");
        stringMethods.put("commandsNoPermission", "COMMANDS_NO_PERMISSION");
        stringMethods.put("commandsPlayerNotOnline", "COMMANDS_PLAYER_NOT_ONLINE");
        stringMethods.put("commandsInvalidNumber", "COMMANDS_INVALID_NUMBER");
        stringMethods.put("pluginReloadMessage", "PLUGIN_RELOAD_MESSAGE");
        stringMethods.put("focusUsage", "FOCUS_USAGE");
        stringMethods.put("focusAlreadyFocusing", "FOCUS_ALREADY_FOCUSING");
        stringMethods.put("focusCannotFocus", "FOCUS_CANNOT_FOCUS");
        stringMethods.put("factionsNotInFactionSelf", "FACTIONS_NOT_IN_FACTION_SELF");
        stringMethods.put("factionsNotInFactionOthers", "FACTIONS_NOT_IN_FACTION_OTHERS");
        stringMethods.put("factionsNoPermission", "FACTIONS_NO_PERMISSION");
        stringMethods.put("unfocusNotFocusing", "UNFOCUS_NOT_FOCUSING");
        stringMethods.put("unfocusUnfocused", "UNFOCUS_UNFOCUSED");
        stringMethods.put("tellLocationMessage", "TELL_LOCATION_MESSAGE");
        stringMethods.put("reportUsage", "REPORT_USAGE");
        stringMethods.put("reportReported", "REPORT_REPORTED");
        stringMethods.put("reportCooldown", "REPORT_COOLDOWN");
        stringMethods.put("reportCooldownExpired", "REPORT_COOLDOWN_EXPIRED");
        stringMethods.put("requestUsage", "REQUEST_USAGE");
        stringMethods.put("requestRequested", "REQUEST_REQUESTED");
        stringMethods.put("requestCooldown", "REQUEST_COOLDOWN");
        stringMethods.put("requestCooldownExpired", "REQUEST_COOLDOWN_EXPIRED");
        stringMethods.put("spawnCreditsAmountChanged", "SPAWN_CREDITS_AMOUNT_CHANGED");
        stringMethods.put("spawnCreditsAmountChangedStaff", "SPAWN_CREDITS_AMOUNT_CHANGED_STAFF");
        stringMethods.put("spawnCreditsAmountCheckSelf", "SPAWN_CREDITS_AMOUNT_CHECK_SELF");
        stringMethods.put("spawnCreditsAmountCheckOthers", "SPAWN_CREDITS_AMOUNT_CHECK_OTHERS");

        Map<String, String> listMethods = new LinkedHashMap<>();
        listMethods.put("coordsMessage", "COORDS_MESSAGE");
        listMethods.put("helpMessage", "HELP_MESSAGE");
        listMethods.put("focusFocused", "FOCUS_FOCUSED");
        listMethods.put("listCommand", "LIST_COMMAND");
        listMethods.put("reportFormat", "REPORT_FORMAT");
        listMethods.put("requestFormat", "REQUEST_FORMAT");
        listMethods.put("spawnCreditsPlayerUsage", "SPAWN_CREDITS_PLAYER_USAGE");
        listMethods.put("spawnCreditsAdminUsage", "SPAWN_CREDITS_ADMIN_USAGE");

        Map<String, Object> originals = new HashMap<>();
        LegacyTopCommandsMessages messages = new LegacyTopCommandsMessages();
        try {
            for(Map.Entry<String, String> entry : stringMethods.entrySet()) {
                Field field = Language.class.getField(entry.getValue());
                originals.put(entry.getValue(), field.get(null));
                String value = "V_" + entry.getValue();
                field.set(null, value);
                Method method = LegacyTopCommandsMessages.class.getMethod(entry.getKey());
                assertEquals(value, method.invoke(messages));
            }
            for(Map.Entry<String, String> entry : listMethods.entrySet()) {
                Field field = Language.class.getField(entry.getValue());
                originals.put(entry.getValue(), field.get(null));
                List<String> value = Collections.singletonList("L_" + entry.getValue());
                field.set(null, value);
                Method method = LegacyTopCommandsMessages.class.getMethod(entry.getKey());
                assertSame(value, method.invoke(messages));
            }
            Language.PREFIX = "CHANGED";
            List<String> changed = Collections.singletonList("CHANGED_LIST");
            Language.COORDS_MESSAGE = changed;
            assertEquals("CHANGED", messages.prefix());
            assertSame(changed, messages.coordsMessage());
        } finally {
            for(Map.Entry<String, Object> entry : originals.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
