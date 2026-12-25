package me.qiooip.lazarus.modules.conquest.storage;

import me.qiooip.lazarus.games.conquest.ConquestData;

public interface ConquestJsonCodec {

    String serialize(ConquestData conquest);

    ConquestData deserialize(String content);
}
