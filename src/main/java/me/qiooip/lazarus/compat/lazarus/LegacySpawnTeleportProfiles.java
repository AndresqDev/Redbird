package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportProfiles;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;

public final class LegacySpawnTeleportProfiles implements SpawnTeleportProfiles {

    @Override
    public Profile profile(Player player) {
        Userdata userdata = Lazarus.getInstance().getUserdataManager().getUserdata(player);
        return new Profile() {
            @Override
            public int spawnCredits() {
                return userdata.getSpawnCredits();
            }

            @Override
            public void decrementSpawnCredits() {
                userdata.decrementSpawnCredits();
            }
        };
    }
}
