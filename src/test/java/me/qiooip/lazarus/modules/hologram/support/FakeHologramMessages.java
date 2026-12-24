package me.qiooip.lazarus.modules.hologram.support;

import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeHologramMessages implements HologramMessages {

    public String prefix = "P";
    public List<String> adminUsage = new ArrayList<>(Arrays.asList("A1", "A2"));
    public List<String> playerUsage = Collections.singletonList("PNOPERM");
    public final Map<HologramMessage, String> messages = new EnumMap<>(HologramMessage.class);

    public FakeHologramMessages() {
        this.put(HologramMessage.EXCEPTIONS_DOESNT_EXIST, "EXCEPTIONS_DOESNT_EXIST <id>");
        this.put(HologramMessage.EXCEPTIONS_TYPE_NOT_FOUND, "EXCEPTIONS_TYPE_NOT_FOUND <type>");
        this.put(HologramMessage.EXCEPTIONS_LINE_DOESNT_EXIST, "EXCEPTIONS_LINE_DOESNT_EXIST <lineIndex>");
        this.put(HologramMessage.EXCEPTIONS_CANT_INSERT_LINE, "EXCEPTIONS_CANT_INSERT_LINE <lineIndex>");
        this.put(HologramMessage.ADD_LINE_LINE_ADDED, "ADD_LINE_LINE_ADDED <id>");
        this.put(HologramMessage.DELETE_DELETED, "DELETE_DELETED <id>");
        this.put(HologramMessage.INSERT_LINE_INSERTED, "INSERT_LINE_INSERTED <id>");
        this.put(HologramMessage.REMOVE_LINE_REMOVED, "REMOVE_LINE_REMOVED <id>");
        this.put(HologramMessage.TELEPORT_TELEPORTED, "TELEPORT_TELEPORTED <id>");
        this.put(HologramMessage.UPDATE_LINE_UPDATED, "UPDATE_LINE_UPDATED <id>");
        this.put(HologramMessage.COMMANDS_COMMAND_NOT_FOUND, "COMMANDS_COMMAND_NOT_FOUND <command>");
    }

    public FakeHologramMessages put(HologramMessage message, String value) {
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
    public List<String> playerUsage() {
        return this.playerUsage;
    }

    @Override
    public String message(HologramMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
