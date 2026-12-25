package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessage;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessages;

import java.util.List;

public final class LegacyFreezeMessages implements FreezeMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(FreezeMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            case FREEZE_USAGE: return Language.FREEZE_USAGE;
            case FREEZE_DISABLED_COMMAND_MESSAGE: return Language.FREEZE_DISABLED_COMMAND_MESSAGE;
            case FREEZE_FREEZED_ALL: return Language.FREEZE_FREEZED_ALL;
            case FREEZE_UNFREEZED_ALL: return Language.FREEZE_UNFREEZED_ALL;
            case FREEZE_FREEZED_STAFF_MESSAGE: return Language.FREEZE_FREEZED_STAFF_MESSAGE;
            case FREEZE_UNFREEZED_STAFF_MESSAGE: return Language.FREEZE_UNFREEZED_STAFF_MESSAGE;
            case FREEZE_UNFREEZED_MESSAGE_TARGET: return Language.FREEZE_UNFREEZED_MESSAGE_TARGET;
            case FREEZE_PVP_DENY_MESSAGE_DAMAGER: return Language.FREEZE_PVP_DENY_MESSAGE_DAMAGER;
            case FREEZE_PVP_DENY_MESSAGE_VICTIM: return Language.FREEZE_PVP_DENY_MESSAGE_VICTIM;
            case FREEZE_QUIT_WHEN_FROZEN: return Language.FREEZE_QUIT_WHEN_FROZEN;
            case FREEZE_CAN_NOT_FREEZE_PLAYER: return Language.FREEZE_CAN_NOT_FREEZE_PLAYER;
            default: throw new IllegalArgumentException("Unknown freeze message: " + message);
        }
    }

    @Override
    public List<String> frozenMessageLines() {
        return Language.FROZEN_MESSAGE;
    }
}
