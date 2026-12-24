package me.qiooip.lazarus.modules.deathban.support;

import me.qiooip.lazarus.modules.deathban.api.DeathbanMessage;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeDeathbanMessages implements DeathbanMessages {

    public String prefix = "P";
    public List<String> deathbanUsage = new ArrayList<>(Arrays.asList("D1", "D2"));
    public List<String> deathbanCheck = new ArrayList<>(Arrays.asList(
        "C1:<player>", "C2:<duration>", "C3:<reason>", "C4:<location>"));
    public List<String> livesUsage = new ArrayList<>(Arrays.asList("L1", "L2"));
    public final Map<DeathbanMessage, String> messages = new EnumMap<>(DeathbanMessage.class);

    public FakeDeathbanMessages() {
        this.put(DeathbanMessage.DEATHBAN_BAN_MESSAGE, "BAN <time> <reason>");
        this.put(DeathbanMessage.DEATHBAN_JOIN_AGAIN_FOR_REVIVE, "JOIN <amount>");
        this.put(DeathbanMessage.DEATHBAN_PLAYER_NOT_DEATHBANNED, "NOT_BANNED <player>");
        this.put(DeathbanMessage.DEATHBAN_REVIVED_PLAYER, "REVIVED <player> <target>");
        this.put(DeathbanMessage.LIVES_CHECK_SELF, "SELF <lives>");
        this.put(DeathbanMessage.LIVES_CHECK_OTHERS, "OTHERS <player> <lives>");
        this.put(DeathbanMessage.LIVES_PLAYER_NOT_DEATHBANNED, "LIVES_NOT_BANNED <player>");
        this.put(DeathbanMessage.LIVES_SUCCESSFULLY_REVIVED_PLAYER, "LIVES_REVIVED <player>");
        this.put(DeathbanMessage.LIVES_SUCCESSFULLY_SENT_LIVES, "SENT <amount> <player>");
        this.put(DeathbanMessage.LIVES_SUCCESSFULLY_RECEIVED_LIVES, "RECEIVED <amount> <player>");
        this.put(DeathbanMessage.LIVES_ADDED, "ADDED <amount> <player>");
        this.put(DeathbanMessage.LIVES_ADD_RECEIVED, "ADD_RECEIVED <amount> <player>");
        this.put(DeathbanMessage.LIVES_SET, "SET <amount> <player>");
        this.put(DeathbanMessage.LIVES_SET_RECEIVED, "SET_RECEIVED <amount> <player>");
        this.put(DeathbanMessage.LIVES_NOT_ENOUGH_LIVES, "NOT_ENOUGH <amount>");
        this.put(DeathbanMessage.COMMANDS_PLAYER_NOT_FOUND, "PLAYER_NOT_FOUND <player>");
    }

    public FakeDeathbanMessages put(DeathbanMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(DeathbanMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> deathbanCommandUsage() {
        return this.deathbanUsage;
    }

    @Override
    public List<String> deathbanCommandCheck() {
        return this.deathbanCheck;
    }

    @Override
    public List<String> livesUsage() {
        return this.livesUsage;
    }
}
