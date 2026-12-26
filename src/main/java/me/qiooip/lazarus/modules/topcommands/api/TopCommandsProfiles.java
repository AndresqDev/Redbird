package me.qiooip.lazarus.modules.topcommands.api;

import org.bukkit.entity.Player;

public interface TopCommandsProfiles {

    Profile profile(Player player);

    interface Profile {

        int spawnCredits();

        void changeSpawnCredits(int value);
    }
}
