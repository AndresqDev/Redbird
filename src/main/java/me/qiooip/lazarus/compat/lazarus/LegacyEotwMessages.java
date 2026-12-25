package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.eotw.api.EotwMessages;

import java.util.List;

public final class LegacyEotwMessages implements EotwMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String kitPrefix() {
        return Language.KIT_PREFIX;
    }

    @Override
    public String alreadyRunning() {
        return Language.EOTW_ALREADY_RUNNING;
    }

    @Override
    public String noEotwKoth() {
        return Language.EOTW_NO_EOTW_KOTH;
    }

    @Override
    public String timerStarted(int delay) {
        return Language.EOTW_TIMER_STARTED.replace("<seconds>", String.valueOf(delay));
    }

    @Override
    public String broadcastStart() {
        return Language.EOTW_BROADCAST_START;
    }

    @Override
    public String notRunning() {
        return Language.EOTW_NOT_RUNNING;
    }

    @Override
    public String broadcastStop() {
        return Language.EOTW_BROADCAST_STOP;
    }

    @Override
    public String pvpTimerDisabled() {
        return Language.EOTW_PVP_TIMER_DISABLED;
    }

    @Override
    public String noPermission() {
        return Language.COMMANDS_NO_PERMISSION;
    }

    @Override
    public String consoleOnly() {
        return Language.COMMANDS_FOR_CONSOLE_ONLY;
    }

    @Override
    public String invalidDuration() {
        return Language.COMMANDS_INVALID_DURATION;
    }

    @Override
    public List<String> usage() {
        return Language.EOTW_COMMAND_USAGE;
    }
}
