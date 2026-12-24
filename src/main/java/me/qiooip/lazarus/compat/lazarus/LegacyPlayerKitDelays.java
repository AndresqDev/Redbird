package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.profiles.api.PlayerKitDelays;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;

import java.util.UUID;

public final class LegacyPlayerKitDelays implements PlayerKitDelays {

    private final ProfilesApi userdataManager;

    public LegacyPlayerKitDelays(ProfilesApi userdataManager) {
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
