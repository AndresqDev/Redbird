package me.qiooip.lazarus.modules.rankrevive.support;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessage;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeRankReviveMessages implements RankReviveMessages {

    public String prefix = "P";
    public final Map<RankReviveMessage, String> messages = new EnumMap<>(RankReviveMessage.class);

    public FakeRankReviveMessages() {
        for(RankReviveMessage message : RankReviveMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeRankReviveMessages put(RankReviveMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(RankReviveMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
