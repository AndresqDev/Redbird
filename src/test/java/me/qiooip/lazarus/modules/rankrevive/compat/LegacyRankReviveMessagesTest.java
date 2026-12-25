package me.qiooip.lazarus.modules.rankrevive.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyRankReviveMessagesTest {

    private static final Map<RankReviveMessage, String> FIELDS = new HashMap<>();

    static {
        FIELDS.put(RankReviveMessage.COMMANDS_FOR_PLAYERS_ONLY, "COMMANDS_FOR_PLAYERS_ONLY");
        FIELDS.put(RankReviveMessage.COMMANDS_PLAYER_NOT_FOUND, "COMMANDS_PLAYER_NOT_FOUND");
        FIELDS.put(RankReviveMessage.RANK_REVIVE_USAGE, "RANK_REVIVE_USAGE");
        FIELDS.put(RankReviveMessage.RANK_REVIVE_NO_PERMISSION, "RANK_REVIVE_NO_PERMISSION");
        FIELDS.put(RankReviveMessage.RANK_REVIVE_NOT_DEATHBANNED, "RANK_REVIVE_NOT_DEATHBANNED");
        FIELDS.put(RankReviveMessage.RANK_REVIVE_COOLDOWN_ACTIVE, "RANK_REVIVE_COOLDOWN_ACTIVE");
        FIELDS.put(RankReviveMessage.RANK_REVIVE_BROADCAST_MESSAGE, "RANK_REVIVE_BROADCAST_MESSAGE");
    }

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(Map.Entry<RankReviveMessage, String> entry : FIELDS.entrySet()) {
                Field field = Language.class.getField(entry.getValue());
                oldValues.put(entry.getValue(), field.get(null));
                field.set(null, "V:" + entry.getKey().name());
            }
            LegacyRankReviveMessages messages = new LegacyRankReviveMessages();
            assertEquals("LP", messages.prefix());
            for(RankReviveMessage message : RankReviveMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField("RANK_REVIVE_BROADCAST_MESSAGE").set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(RankReviveMessage.RANK_REVIVE_BROADCAST_MESSAGE));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
