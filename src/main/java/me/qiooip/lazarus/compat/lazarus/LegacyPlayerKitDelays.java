package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.profiles.api.PlayerKitDelays;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.UserdataManager;

import java.util.UUID;

public final class LegacyPlayerKitDelays implements PlayerKitDelays {

    private final UserdataManager userdataManager;

    public LegacyPlayerKitDelays(UserdataManager userdataManager) {
        this.userdataManager = userdataManager;
    }

    @Override
    public boolean contains(UUID playerId, String kitName) {
        return this.userdata(playerId).getKitDelays().containsKey(kitName);
    }

    @Override
    public Long get(UUID playerId, String kitName) {
        return this.userdata(playerId).getKitDelays().get(kitName);
    }

    @Override
    public void put(UUID playerId, String kitName, long availableAt) {
        this.userdata(playerId).getKitDelays().put(kitName, availableAt);
    }

    private Userdata userdata(UUID playerId) {
        return this.userdataManager.getUserdata(playerId);
    }
}
