package me.qiooip.lazarus.modules.timers.api;

import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public interface TimersFactions {

    List<TimersFaction> playerFactions();

    TimersFaction playerFaction(UUID uuid);

    void removeStuckInitialLocation(Player player);
}
