package me.qiooip.lazarus.modules.leaderboard.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessage;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyLeaderboardMessagesTest {

    @Test
    void prefixMessagesTitlesAndFormatsReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        String[] fixedFields = {"LEADERBOARDS_KILLS_TITLE", "LEADERBOARDS_KILLS_LINE_FORMAT",
            "LEADERBOARDS_DEATHS_TITLE", "LEADERBOARDS_DEATHS_LINE_FORMAT",
            "LEADERBOARDS_BALANCE_TITLE", "LEADERBOARDS_BALANCE_LINE_FORMAT",
            "LEADERBOARDS_KILLSTREAK_TITLE", "LEADERBOARDS_KILLSTREAK_LINE_FORMAT"};

        try {
            Language.PREFIX = "LP";
            for(LeaderboardMessage message : LeaderboardMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            for(String name : fixedFields) {
                Field field = Language.class.getField(name);
                oldValues.put(name, field.get(null));
                field.set(null, "LIVE:" + name);
            }

            LegacyLeaderboardMessages messages = new LegacyLeaderboardMessages();

            assertEquals("LP", messages.prefix());
            for(LeaderboardMessage message : LeaderboardMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            for(PlayerBoardType type : PlayerBoardType.values()) {
                assertEquals("LIVE:LEADERBOARDS_" + type.name() + "_TITLE", messages.playerTitle(type));
                assertEquals("LIVE:LEADERBOARDS_" + type.name() + "_LINE_FORMAT",
                    messages.playerLineFormat(type));
            }

            Language.PREFIX = "CHANGED";
            Language.class.getField(LeaderboardMessage.LEADERBOARDS_COMMAND_USAGE.name()).set(null, "UPDATED");
            Language.LEADERBOARDS_KILLS_TITLE = "NEW_TITLE";
            Language.LEADERBOARDS_KILLS_LINE_FORMAT = "NEW_LINE";
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(LeaderboardMessage.LEADERBOARDS_COMMAND_USAGE));
            assertEquals("NEW_TITLE", messages.playerTitle(PlayerBoardType.KILLS));
            assertEquals("NEW_LINE", messages.playerLineFormat(PlayerBoardType.KILLS));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
