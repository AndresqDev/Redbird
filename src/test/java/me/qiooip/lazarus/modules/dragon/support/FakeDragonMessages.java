package me.qiooip.lazarus.modules.dragon.support;

import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeDragonMessages implements DragonMessages {

    public String prefix = "P";
    public final Map<DragonMessage, String> messages = new EnumMap<>(DragonMessage.class);
    public List<String> infoLines = new ArrayList<>(Collections.singletonList("INFO <health> <location>"));
    public List<String> startedLines = new ArrayList<>(
        Collections.singletonList("STARTED <health> <world> <x> <y> <z>"));
    public List<String> endedLines = new ArrayList<>(
        Collections.singletonList("ENDED <killer> <damager1> <damager2> <damager3>"));
    public List<String> adminUsage = new ArrayList<>(Collections.singletonList("ADMIN_USAGE"));
    public List<String> playerUsage = new ArrayList<>(Collections.singletonList("PLAYER_USAGE"));

    public FakeDragonMessages() {
        this.put(DragonMessage.COMMANDS_COMMAND_NOT_FOUND, "NOT_FOUND <command>");
        this.put(DragonMessage.COMMANDS_FOR_PLAYERS_ONLY, "FOR_PLAYERS_ONLY");
        this.put(DragonMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(DragonMessage.COMMANDS_INVALID_NUMBER, "INVALID_NUMBER");
        this.put(DragonMessage.ENDER_DRAGON_EXCEPTION_NOT_RUNNING, "NOT_RUNNING");
        this.put(DragonMessage.ENDER_DRAGON_EXCEPTION_SPAWN_NOT_SET, "SPAWN_NOT_SET");
        this.put(DragonMessage.ENDER_DRAGON_SPAWN_NOT_SET, "INFO_SPAWN_NOT_SET");
        this.put(DragonMessage.ENDER_DRAGON_START_ALREADY_RUNNING, "ALREADY_RUNNING");
        this.put(DragonMessage.ENDER_DRAGON_STOP_STOPPED, "STOPPED");
        this.put(DragonMessage.ENDER_DRAGON_SET_HEALTH_USAGE, "SET_HEALTH_USAGE");
        this.put(DragonMessage.ENDER_DRAGON_SET_HEALTH_CHANGED, "SET_HEALTH_CHANGED <amount>");
        this.put(DragonMessage.ENDER_DRAGON_SET_SPAWN_NOT_IN_END, "SET_SPAWN_NOT_IN_END");
        this.put(DragonMessage.ENDER_DRAGON_SET_SPAWN_SET, "SET_SPAWN_SET <location>");
        this.put(DragonMessage.ENDER_DRAGON_DAMAGER_FORMAT, "DAMAGER <player>:<damage>");
    }

    public FakeDragonMessages put(DragonMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(DragonMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> infoLines() {
        return this.infoLines;
    }

    @Override
    public List<String> startedLines() {
        return this.startedLines;
    }

    @Override
    public List<String> endedLines() {
        return this.endedLines;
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
