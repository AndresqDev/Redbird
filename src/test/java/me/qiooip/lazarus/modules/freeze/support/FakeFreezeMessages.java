package me.qiooip.lazarus.modules.freeze.support;

import me.qiooip.lazarus.modules.freeze.api.FreezeMessage;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeFreezeMessages implements FreezeMessages {

    public String prefix = "P";
    public final Map<FreezeMessage, String> messages = new EnumMap<>(FreezeMessage.class);
    public List<String> frozenMessageLines = new ArrayList<>(Arrays.asList("FROZEN1", "FROZEN2"));

    public FakeFreezeMessages() {
        this.put(FreezeMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(FreezeMessage.COMMANDS_PLAYER_NOT_ONLINE, "OFFLINE <player>");
        this.put(FreezeMessage.FREEZE_USAGE, "USAGE");
        this.put(FreezeMessage.FREEZE_DISABLED_COMMAND_MESSAGE, "DISABLED");
        this.put(FreezeMessage.FREEZE_FREEZED_ALL, "ALL_FROZEN <player>");
        this.put(FreezeMessage.FREEZE_UNFREEZED_ALL, "ALL_UNFROZEN <player>");
        this.put(FreezeMessage.FREEZE_FREEZED_STAFF_MESSAGE, "FROZEN <target> <player>");
        this.put(FreezeMessage.FREEZE_UNFREEZED_STAFF_MESSAGE, "UNFROZEN <target> <player>");
        this.put(FreezeMessage.FREEZE_UNFREEZED_MESSAGE_TARGET, "TARGET_UNFROZEN <player>");
        this.put(FreezeMessage.FREEZE_PVP_DENY_MESSAGE_DAMAGER, "DENY_DAMAGER");
        this.put(FreezeMessage.FREEZE_PVP_DENY_MESSAGE_VICTIM, "DENY_VICTIM <player>");
        this.put(FreezeMessage.FREEZE_QUIT_WHEN_FROZEN, "QUIT <player>");
        this.put(FreezeMessage.FREEZE_CAN_NOT_FREEZE_PLAYER, "CANNOT <player>");
    }

    public FakeFreezeMessages put(FreezeMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(FreezeMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> frozenMessageLines() {
        return this.frozenMessageLines;
    }
}
