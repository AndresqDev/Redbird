package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;

import java.util.Map;
import java.util.UUID;

public interface FactionsJsonCodec {

    String encodeFactions(Map<UUID, Faction> factions);

    Map<UUID, Faction> decodeFactions(String content);

    String encodePlayers(Map<UUID, FactionPlayer> players);

    Map<UUID, FactionPlayer> decodePlayers(String content);
}
