package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.warps.api.WarpMessage;
import me.qiooip.lazarus.modules.warps.api.WarpMessages;

public final class LegacyWarpMessages implements WarpMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(WarpMessage message) {
        switch(message) {
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case WARP_LIST: return Language.WARP_LIST;
            case WARP_TELEPORTED: return Language.WARP_TELEPORTED;
            case WARP_DOESNT_EXIST: return Language.WARP_DOESNT_EXIST;
            case SET_WARP_USAGE: return Language.SET_WARP_USAGE;
            case SET_WARP_CREATED: return Language.SET_WARP_CREATED;
            case SET_WARP_ALREADY_EXIST: return Language.SET_WARP_ALREADY_EXIST;
            case DEL_WARP_USAGE: return Language.DEL_WARP_USAGE;
            case DEL_WARP_DELETED: return Language.DEL_WARP_DELETED;
            case DEL_WARP_DOESNT_EXIST: return Language.DEL_WARP_DOESNT_EXIST;
            default: throw new IllegalArgumentException("Unknown warp message: " + message);
        }
    }
}
