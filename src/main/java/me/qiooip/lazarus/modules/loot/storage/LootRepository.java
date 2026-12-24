package me.qiooip.lazarus.modules.loot.storage;

import me.qiooip.lazarus.games.loot.LootData;

import java.util.List;

public interface LootRepository {

    List<LootData> load();

    void save(List<LootData> loots);
}
