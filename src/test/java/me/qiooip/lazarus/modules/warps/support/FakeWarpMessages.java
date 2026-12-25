package me.qiooip.lazarus.modules.warps.support;

import me.qiooip.lazarus.modules.warps.api.WarpMessage;
import me.qiooip.lazarus.modules.warps.api.WarpMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeWarpMessages implements WarpMessages {

    public String prefix = "P";
    public final Map<WarpMessage, String> messages = new EnumMap<>(WarpMessage.class);

    public FakeWarpMessages() {
        this.put(WarpMessage.COMMANDS_FOR_PLAYERS_ONLY, "FOR_PLAYERS_ONLY");
        this.put(WarpMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(WarpMessage.WARP_LIST, "LIST <warps>");
        this.put(WarpMessage.WARP_TELEPORTED, "TELEPORTED <name>");
        this.put(WarpMessage.WARP_DOESNT_EXIST, "MISSING <name>");
        this.put(WarpMessage.SET_WARP_USAGE, "SET_USAGE");
        this.put(WarpMessage.SET_WARP_CREATED, "CREATED <name> <world> <x> <y> <z>");
        this.put(WarpMessage.SET_WARP_ALREADY_EXIST, "EXISTS <name>");
        this.put(WarpMessage.WARP_DOESNT_EXIST, "MISSING <name>");
        this.put(WarpMessage.DEL_WARP_USAGE, "DEL_USAGE");
        this.put(WarpMessage.DEL_WARP_DELETED, "DELETED <name>");
        this.put(WarpMessage.DEL_WARP_DOESNT_EXIST, "DEL_MISSING <name>");
    }

    public FakeWarpMessages put(WarpMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(WarpMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
