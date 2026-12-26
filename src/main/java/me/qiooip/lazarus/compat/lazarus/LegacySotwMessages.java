package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.sotw.api.SotwMessages;

import java.util.List;

public final class LegacySotwMessages implements SotwMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String kitPrefix() {
        return Language.KIT_PREFIX;
    }

    @Override
    public String started() {
        return Language.SOTW_STARTED;
    }

    @Override
    public String ended() {
        return Language.SOTW_ENDED;
    }

    @Override
    public String notRunning() {
        return Language.SOTW_NOT_RUNNING;
    }

    @Override
    public String alreadyRunning() {
        return Language.SOTW_ALREADY_RUNNING;
    }

    @Override
    public String enabled() {
        return Language.SOTW_ENABLED;
    }

    @Override
    public String alreadyEnabled() {
        return Language.SOTW_ALREADY_ENABLED;
    }

    @Override
    public String voidFix() {
        return Language.SOTW_VOID_FIX;
    }

    @Override
    public String timeStatus() {
        return Language.SOTW_TIME_STATUS;
    }

    @Override
    public String hidePlayersEnabled() {
        return Language.SOTW_HIDE_PLAYERS_ENABLED;
    }

    @Override
    public String hidePlayersDisabled() {
        return Language.SOTW_HIDE_PLAYERS_DISABLED;
    }

    @Override
    public List<String> adminUsage() {
        return Language.SOTW_ADMIN_COMMAND_USAGE;
    }

    @Override
    public List<String> playerUsage() {
        return Language.SOTW_PLAYER_COMMAND_USAGE;
    }

    @Override
    public String noPermission() {
        return Language.COMMANDS_NO_PERMISSION;
    }

    @Override
    public String forPlayersOnly() {
        return Language.COMMANDS_FOR_PLAYERS_ONLY;
    }

    @Override
    public String invalidDuration() {
        return Language.COMMANDS_INVALID_DURATION;
    }
}
