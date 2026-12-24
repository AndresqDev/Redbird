package me.qiooip.lazarus.modules.profiles.api;

import java.util.UUID;

public interface PlayerKitDelays {

    boolean contains(UUID playerId, String kitName);

    Long get(UUID playerId, String kitName);

    void put(UUID playerId, String kitName, long availableAt);
}
