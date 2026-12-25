package me.qiooip.lazarus.modules.conquest.storage;

import me.qiooip.lazarus.games.conquest.ConquestData;

public interface ConquestRepository {

    ConquestLoadResult load();

    void save(ConquestData conquest);
}
