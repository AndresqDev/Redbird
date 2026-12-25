package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportMessage;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportMessages;

public final class LegacySpawnTeleportMessages implements SpawnTeleportMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(SpawnTeleportMessage message) {
        switch(message) {
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case SPAWN_CREDITS_NOT_ENOUGH_CREDITS: return Language.SPAWN_CREDITS_NOT_ENOUGH_CREDITS;
            case SPAWN_CREDITS_TELEPORTED: return Language.SPAWN_CREDITS_TELEPORTED;
            case SPAWN_DOESNT_EXIST: return Language.SPAWN_DOESNT_EXIST;
            case SPAWN_ALREADY_TELEPORTING: return Language.SPAWN_ALREADY_TELEPORTING;
            case SPAWN_TELEPORT_STARTED: return Language.SPAWN_TELEPORT_STARTED;
            case SPAWN_TELEPORT_CANCELLED_MOVED: return Language.SPAWN_TELEPORT_CANCELLED_MOVED;
            case SPAWN_TELEPORT_CANCELLED_DAMAGE: return Language.SPAWN_TELEPORT_CANCELLED_DAMAGE;
            case SPAWN_TELEPORTED: return Language.SPAWN_TELEPORTED;
            default: throw new IllegalArgumentException("Unknown spawn teleport message: " + message);
        }
    }
}
