package me.qiooip.lazarus.modules.koth.support;

import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeKothMessages implements KothMessages {

    public String kothPrefix = "P";
    public String kitPrefix = "KP";
    public String prefix = "GP";
    public final Map<KothMessage, String> messages = new EnumMap<>(KothMessage.class);
    public List<String> startedLines = new ArrayList<>(Collections.singletonList("STARTED <koth>"));
    public List<String> adminUsage = new ArrayList<>(Collections.singletonList("ADMIN_USAGE"));
    public List<String> playerUsage = new ArrayList<>(Collections.singletonList("PLAYER_USAGE"));

    public FakeKothMessages() {
        this.put(KothMessage.COMMANDS_COMMAND_NOT_FOUND, "NOT_FOUND <command>");
        this.put(KothMessage.COMMANDS_FOR_PLAYERS_ONLY, "FOR_PLAYERS_ONLY");
        this.put(KothMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(KothMessage.COMMANDS_INVALID_NUMBER, "INVALID_NUMBER");
        this.put(KothMessage.COMMANDS_INVALID_DURATION, "INVALID_DURATION");
        this.put(KothMessage.KOTH_COMMAND_HEADER, "HEADER");
        this.put(KothMessage.KOTH_COMMAND_FOOTER, "FOOTER");
        this.put(KothMessage.KOTH_EXCEPTION_DOESNT_EXIST, "EXISTS <koth>");
        this.put(KothMessage.KOTH_EXCEPTION_NOT_RUNNING, "NOT_RUNNING <koth>");
        this.put(KothMessage.KOTH_EXCEPTION_MAX_RUNNING_KOTHS_AMOUNT_REACHED, "MAX");
        this.put(KothMessage.KOTH_AREA_USAGE, "AREA_USAGE");
        this.put(KothMessage.KOTH_AREA_MAKE_A_SELECTION, "AREA_MAKE_SELECTION");
        this.put(KothMessage.KOTH_AREA_SET_BOTH_POSITIONS, "AREA_SET_BOTH");
        this.put(KothMessage.KOTH_AREA_CLAIM_OVERLAPPING, "AREA_OVERLAPPING");
        this.put(KothMessage.KOTH_AREA_CREATED, "AREA_CREATED <player> <koth>");
        this.put(KothMessage.KOTH_CREATE_USAGE, "CREATE_USAGE");
        this.put(KothMessage.KOTH_CREATE_ALREADY_EXISTS, "CREATE_ALREADY <koth>");
        this.put(KothMessage.KOTH_CREATE_MAKE_A_SELECTION, "CREATE_MAKE_SELECTION");
        this.put(KothMessage.KOTH_CREATE_SET_BOTH_POSITIONS, "CREATE_SET_BOTH");
        this.put(KothMessage.KOTH_CREATE_CREATED, "CREATE_CREATED <koth>");
        this.put(KothMessage.KOTH_LIST_COMMAND_TITLE, "TITLE");
        this.put(KothMessage.KOTH_LIST_COMMAND_FORMAT, "LIST <koth>");
        this.put(KothMessage.KOTH_LIST_NO_KOTHS, "NO_KOTHS");
        this.put(KothMessage.KOTH_LOOT_USAGE, "LOOT_USAGE");
        this.put(KothMessage.KOTH_REMOVE_USAGE, "REMOVE_USAGE");
        this.put(KothMessage.KOTH_REMOVE_REMOVED, "REMOVED <koth>");
        this.put(KothMessage.KOTH_START_USAGE, "START_USAGE");
        this.put(KothMessage.KOTH_START_ALREADY_RUNNING, "ALREADY_RUNNING <koth>");
        this.put(KothMessage.KOTH_STOP_USAGE, "STOP_USAGE");
        this.put(KothMessage.KOTH_STOP_STOPPED, "STOPPED <player> <koth>");
        this.put(KothMessage.KOTH_STOP_ALL_STOPPED_ALL, "STOPPED_ALL <player>");
        this.put(KothMessage.KOTH_STOP_ALL_NO_RUNNING_KOTHS, "NO_RUNNING");
        this.put(KothMessage.KOTH_SET_TIME_USAGE, "SET_TIME_USAGE");
        this.put(KothMessage.KOTH_SET_TIME_CHANGED, "SET_TIME <koth> <time>");
        this.put(KothMessage.KOTH_STARTING_TIME_USAGE, "STARTING_TIME_USAGE");
        this.put(KothMessage.KOTH_STARTING_TIME_CHANGED, "STARTING_TIME <koth> <time>");
        this.put(KothMessage.KOTH_END_USAGE, "END_USAGE");
        this.put(KothMessage.KOTH_END_ENDED, "ENDED <koth>");
        this.put(KothMessage.KOTH_FACTION_POINTS_USAGE, "POINTS_USAGE");
        this.put(KothMessage.KOTH_FACTION_POINTS_CHANGED, "POINTS <koth> <points>");
        this.put(KothMessage.KOTH_TELEPORT_USAGE, "TELEPORT_USAGE");
    }

    public FakeKothMessages put(KothMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String kothPrefix() {
        return this.kothPrefix;
    }

    @Override
    public String kitPrefix() {
        return this.kitPrefix;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(KothMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> startedLines() {
        return this.startedLines;
    }

    @Override
    public List<String> adminUsage() {
        return this.adminUsage;
    }

    @Override
    public List<String> playerUsage() {
        return this.playerUsage;
    }
}
