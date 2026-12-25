package me.qiooip.lazarus.modules.spawnteleport.api;

import org.bukkit.entity.Player;

public interface SpawnTeleportProfiles {

    Profile profile(Player player);

    interface Profile {

        int spawnCredits();

        void decrementSpawnCredits();
    }
}
