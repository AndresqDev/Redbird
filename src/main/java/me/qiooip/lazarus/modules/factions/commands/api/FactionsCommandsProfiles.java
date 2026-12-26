package me.qiooip.lazarus.modules.factions.commands.api;

import org.bukkit.entity.Player;

public interface FactionsCommandsProfiles {

    LivesAccount account(Player player);

    interface LivesAccount {

        int getLives();

        void setLives(int lives);
    }
}
