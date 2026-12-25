package me.qiooip.lazarus.modules.mountain.support;

import me.qiooip.lazarus.modules.mountain.api.MountainMessage;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeMountainMessages implements MountainMessages {

    public String prefix = "P";
    public List<String> adminUsage = new ArrayList<>(Arrays.asList("AU1", "AU2"));
    public String commandHeader = "HEADER";
    public String commandFooter = "FOOTER";
    public String listTitle = "TITLE";
    public String listAdminFormat = "ADMIN <id> <mountain>";
    public String listPlayerFormat = "PLAYER <mountain>";
    public List<String> respawned = new ArrayList<>(Arrays.asList("RESPAWN <time>", "RESPAWN2"));
    public final Map<MountainMessage, String> messages = new EnumMap<>(MountainMessage.class);

    public FakeMountainMessages() {
        this.put(MountainMessage.NEXT_RESPAWN, "NEXT <time>");
        this.put(MountainMessage.EXCEPTION_DOESNT_EXISTS, "EXISTS <id>");
        this.put(MountainMessage.CREATE_CREATED, "CREATED <id>");
        this.put(MountainMessage.REMOVE_REMOVED, "REMOVED <id>");
        this.put(MountainMessage.UPDATE_UPDATED, "UPDATED <id>");
        this.put(MountainMessage.RESPAWN_RESPAWNED, "RESPAWNED <mountain>");
        this.put(MountainMessage.COMMANDS_COMMAND_NOT_FOUND, "NOT_FOUND <command>");
    }

    public FakeMountainMessages put(MountainMessage message, String value) {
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
    public String commandHeader() {
        return this.commandHeader;
    }

    @Override
    public String commandFooter() {
        return this.commandFooter;
    }

    @Override
    public String listTitle() {
        return this.listTitle;
    }

    @Override
    public String listAdminFormat() {
        return this.listAdminFormat;
    }

    @Override
    public String listPlayerFormat() {
        return this.listPlayerFormat;
    }

    @Override
    public List<String> respawned() {
        return this.respawned;
    }

    @Override
    public String message(MountainMessage message) {
        return this.messages.getOrDefault(message, message.name());
    }
}
