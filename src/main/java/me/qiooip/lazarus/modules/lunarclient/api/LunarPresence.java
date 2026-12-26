package me.qiooip.lazarus.modules.lunarclient.api;

import java.util.Set;
import java.util.UUID;

public interface LunarPresence {

    boolean isOnLunarClient(UUID uuid);

    Set<UUID> getPlayers();
}
