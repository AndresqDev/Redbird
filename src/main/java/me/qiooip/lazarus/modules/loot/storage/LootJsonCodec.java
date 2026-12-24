package me.qiooip.lazarus.modules.loot.storage;

import me.qiooip.lazarus.games.loot.LootData;

import java.util.List;

public interface LootJsonCodec {

    String serialize(List<LootData> loots);

    List<LootData> deserialize(String content);
}
