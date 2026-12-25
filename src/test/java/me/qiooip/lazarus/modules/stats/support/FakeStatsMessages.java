package me.qiooip.lazarus.modules.stats.support;

import me.qiooip.lazarus.modules.stats.api.StatsMessage;
import me.qiooip.lazarus.modules.stats.api.StatsMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeStatsMessages implements StatsMessages {

    public String prefix = "P";
    public final Map<StatsMessage, String> messages = new EnumMap<>(StatsMessage.class);

    public FakeStatsMessages() {
        this.put(StatsMessage.COMMANDS_FOR_PLAYERS_ONLY, "FOR_PLAYERS_ONLY");
        this.put(StatsMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(StatsMessage.COMMANDS_PLAYER_NOT_ONLINE, "OFFLINE <player>");
    }

    public FakeStatsMessages put(StatsMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(StatsMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
