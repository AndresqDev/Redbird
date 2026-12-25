package me.qiooip.lazarus.modules.king.support;

import me.qiooip.lazarus.modules.king.api.KingMessage;
import me.qiooip.lazarus.modules.king.api.KingMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeKingMessages implements KingMessages {

    public String prefix = "P";
    public List<String> adminUsage = new ArrayList<>(Arrays.asList("AU1", "AU2"));
    public List<String> kingSlain = new ArrayList<>(Arrays.asList("SLAIN <king> <killer>", "SLAIN2"));
    public final Map<KingMessage, String> messages = new EnumMap<>(KingMessage.class);

    public FakeKingMessages() {
        this.put(KingMessage.KING_KINGS_LOCATION, "KING_LOCATION <location>");
        this.put(KingMessage.START_STARTED, "STARTED <location>");
        this.put(KingMessage.STOP_STOPPED, "STOPPED <player>");
        this.put(KingMessage.COMMANDS_PLAYER_NOT_ONLINE, "ONLINE <player>");
        this.put(KingMessage.COMMANDS_COMMAND_NOT_FOUND, "NOT_FOUND <command>");
    }

    public FakeKingMessages put(KingMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public List<String> adminUsage() {
        return this.adminUsage;
    }

    @Override
    public List<String> kingSlain() {
        return this.kingSlain;
    }

    @Override
    public String message(KingMessage message) {
        return this.messages.getOrDefault(message, message.name());
    }
}
