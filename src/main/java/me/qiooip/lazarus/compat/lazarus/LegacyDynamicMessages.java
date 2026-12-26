package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.dynamic.api.DynamicMessages;

import java.util.List;

public final class LegacyDynamicMessages implements DynamicMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String spawnerPlaceNether() {
        return Language.SPAWNERS_DISABLE_PLACE_NETHER;
    }

    @Override
    public String spawnerPlaceEnd() {
        return Language.SPAWNERS_DISABLE_PLACE_END;
    }

    @Override
    public String spawnerBreakNether() {
        return Language.SPAWNERS_DISABLE_BREAK_NETHER;
    }

    @Override
    public String spawnerBreakEnd() {
        return Language.SPAWNERS_DISABLE_BREAK_END;
    }

    @Override
    public String commandsCooldown() {
        return Language.COMMANDS_COOLDOWN;
    }

    @Override
    public String playerAlreadyOnline() {
        return Language.PLAYER_ALREADY_ONLINE;
    }

    @Override
    public String joinFullServerMessage() {
        return Language.JOIN_FULL_SERVER_MESSAGE;
    }

    @Override
    public List<String> joinWelcomeMessage() {
        return Language.JOIN_WELCOME_MESSAGE;
    }

    @Override
    public String staffJoinMessage() {
        return Language.STAFF_JOIN_MESSAGE;
    }

    @Override
    public String staffQuitMessage() {
        return Language.STAFF_QUIT_MESSAGE;
    }
}
