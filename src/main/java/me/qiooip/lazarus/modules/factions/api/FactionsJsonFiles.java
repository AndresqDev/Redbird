package me.qiooip.lazarus.modules.factions.api;

public interface FactionsJsonFiles {

    String readFactions();

    void writeFactions(String content);

    String readPlayers();

    void writePlayers(String content);

    void deletePlayers();
}
