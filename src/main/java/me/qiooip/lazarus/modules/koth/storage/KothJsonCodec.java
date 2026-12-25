package me.qiooip.lazarus.modules.koth.storage;

import me.qiooip.lazarus.games.koth.KothData;

import java.util.List;

public interface KothJsonCodec {

    String serialize(List<KothData> koths);

    List<KothData> deserialize(String content);
}
