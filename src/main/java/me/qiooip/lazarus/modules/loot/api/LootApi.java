package me.qiooip.lazarus.modules.loot.api;

import me.qiooip.lazarus.games.loot.LootData;

public interface LootApi {

    LootData createLoot(String name);

    void removeLoot(String name);

    LootData getLootByName(String name);
}
