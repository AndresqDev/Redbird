package me.qiooip.lazarus.modules.spawnteleport.support;

import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportMessage;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportMessages;

public final class FakeSpawnTeleportMessages implements SpawnTeleportMessages {

    @Override
    public String prefix() {
        return "P";
    }

    @Override
    public String message(SpawnTeleportMessage message) {
        switch(message) {
            case SPAWN_TELEPORT_STARTED: return "started:<time>";
            case SPAWN_CREDITS_TELEPORTED: return "credits:<amount>";
            case SPAWN_DOESNT_EXIST: return "missing:<world>";
            case SPAWN_TELEPORTED: return "teleported:<world>";
            default: return message.name();
        }
    }
}
