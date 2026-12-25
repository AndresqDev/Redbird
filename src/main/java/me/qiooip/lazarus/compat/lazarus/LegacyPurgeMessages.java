package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.purge.api.PurgeMessage;
import me.qiooip.lazarus.modules.purge.api.PurgeMessages;

import java.util.List;

public final class LegacyPurgeMessages implements PurgeMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String kitPrefix() {
        return Language.KIT_PREFIX;
    }

    @Override
    public String message(PurgeMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_INVALID_DURATION: return Language.COMMANDS_INVALID_DURATION;
            case PURGE_ALREADY_RUNNING: return Language.PURGE_ALREADY_RUNNING;
            case PURGE_STARTED: return Language.PURGE_STARTED;
            case PURGE_BROADCAST_START: return Language.PURGE_BROADCAST_START;
            case PURGE_BROADCAST_STOP: return Language.PURGE_BROADCAST_STOP;
            case PURGE_NOT_RUNNING: return Language.PURGE_NOT_RUNNING;
            default: throw new IllegalArgumentException("Unknown purge message: " + message);
        }
    }

    @Override
    public List<String> commandUsage() {
        return Language.PURGE_COMMAND_USAGE;
    }
}
