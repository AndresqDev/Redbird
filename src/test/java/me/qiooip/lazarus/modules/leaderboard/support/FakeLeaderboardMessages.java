package me.qiooip.lazarus.modules.leaderboard.support;

import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessage;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;

import java.util.EnumMap;
import java.util.Map;

public final class FakeLeaderboardMessages implements LeaderboardMessages {

    public String prefix = "P";
    public final Map<LeaderboardMessage, String> messages = new EnumMap<>(LeaderboardMessage.class);
    public final Map<PlayerBoardType, String> titles = new EnumMap<>(PlayerBoardType.class);
    public final Map<PlayerBoardType, String> lineFormats = new EnumMap<>(PlayerBoardType.class);

    public FakeLeaderboardMessages() {
        this.put(LeaderboardMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(LeaderboardMessage.LEADERBOARDS_COMMAND_USAGE, "USAGE");
        this.put(LeaderboardMessage.LEADERBOARDS_TYPE_DOESNT_EXIST, "TYPE_MISSING <type>");
        this.put(LeaderboardMessage.LEADERBOARDS_KITMAP_MODE_ONLY, "KITMAP_ONLY");
        this.put(LeaderboardMessage.LEADERBOARDS_NO_LEADERBOARDS, "EMPTY");
        this.put(LeaderboardMessage.LEADERBOARDS_COMMAND_HEADER, "HEADER");
        this.put(LeaderboardMessage.LEADERBOARDS_COMMAND_FOOTER, "FOOTER");
        for(PlayerBoardType type : PlayerBoardType.values()) {
            this.titles.put(type, "TITLE_" + type.name());
            this.lineFormats.put(type, "LINE_" + type.name() + " <number> <player> <value>");
        }
    }

    public FakeLeaderboardMessages put(LeaderboardMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(LeaderboardMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public String playerTitle(PlayerBoardType type) {
        return this.titles.get(type);
    }

    @Override
    public String playerLineFormat(PlayerBoardType type) {
        return this.lineFormats.get(type);
    }
}
