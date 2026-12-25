package me.qiooip.lazarus.modules.conquest.support;

import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeConquestMessages implements ConquestMessages {

    public String prefix = "P";
    public final Map<ConquestMessage, String> messages = new EnumMap<>(ConquestMessage.class);
    public List<String> startedLines = new ArrayList<>(Collections.singletonList("STARTED <points> <red_location>"));
    public List<String> infoLines = new ArrayList<>(Arrays.asList("INFO <red_location>", "CAP <captime>", "WIN <points>"));
    public List<String> adminUsage = new ArrayList<>(Collections.singletonList("ADMIN_USAGE"));
    public List<String> playerUsage = new ArrayList<>(Collections.singletonList("PLAYER_USAGE"));

    public FakeConquestMessages() {
        this.put(ConquestMessage.COMMANDS_COMMAND_NOT_FOUND, "NOT_FOUND <command>");
        this.put(ConquestMessage.COMMANDS_FOR_PLAYERS_ONLY, "FOR_PLAYERS_ONLY");
        this.put(ConquestMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(ConquestMessage.COMMANDS_INVALID_NUMBER, "INVALID_NUMBER");
        this.put(ConquestMessage.CONQUEST_EXCEPTION_NOT_RUNNING, "NOT_RUNNING");
        this.put(ConquestMessage.CONQUEST_EXCEPTION_INVALID_ZONE, "INVALID_ZONE");
        this.put(ConquestMessage.CONQUEST_AREA_MAKE_A_SELECTION, "AREA_MAKE_SELECTION");
        this.put(ConquestMessage.CONQUEST_AREA_SET_BOTH_POSITIONS, "AREA_SET_BOTH");
        this.put(ConquestMessage.CONQUEST_AREA_CLAIM_OVERLAPPING, "AREA_OVERLAPPING");
        this.put(ConquestMessage.CONQUEST_AREA_CREATED, "AREA_CREATED <player>");
        this.put(ConquestMessage.CONQUEST_INFO_NOT_SETUP, "INFO_NOT_SETUP");
        this.put(ConquestMessage.CONQUEST_SET_CAPZONE_USAGE, "SET_CAPZONE_USAGE");
        this.put(ConquestMessage.CONQUEST_SET_CAPZONE_MAKE_A_SELECTION, "SET_CAPZONE_MAKE_SELECTION");
        this.put(ConquestMessage.CONQUEST_SET_CAPZONE_SET_BOTH_POSITIONS, "SET_CAPZONE_SET_BOTH");
        this.put(ConquestMessage.CONQUEST_SET_CAPZONE_CREATED, "SET_CAPZONE_CREATED <zone>");
        this.put(ConquestMessage.CONQUEST_SET_POINTS_USAGE, "SET_POINTS_USAGE");
        this.put(ConquestMessage.CONQUEST_SET_POINTS_INVALID_FACTION, "INVALID_FACTION <argument>");
        this.put(ConquestMessage.CONQUEST_SET_POINTS_CHANGED, "POINTS <faction> <amount>");
        this.put(ConquestMessage.CONQUEST_START_ALREADY_RUNNING, "ALREADY_RUNNING");
        this.put(ConquestMessage.CONQUEST_START_NOT_SETUP, "NOT_SETUP");
        this.put(ConquestMessage.CONQUEST_STOP_STOPPED, "STOPPED <player>");
        this.put(ConquestMessage.CONQUEST_TELEPORT_USAGE, "TELEPORT_USAGE");
        this.put(ConquestMessage.CONQUEST_TELEPORT_ZONE_NOT_SET, "ZONE_NOT_SET <zone>");
    }

    public FakeConquestMessages put(ConquestMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(ConquestMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> startedLines() {
        return this.startedLines;
    }

    @Override
    public List<String> infoLines() {
        return this.infoLines;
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
