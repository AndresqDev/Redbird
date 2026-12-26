package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public interface PvpFaction {

    UUID id();

    Collection<? extends Player> onlinePlayers();

    boolean isAlly(PvpFaction faction);
}
