package me.qiooip.lazarus.modules.mountain.storage;

import me.qiooip.lazarus.games.mountain.MountainData;

import java.util.List;

public interface MountainJsonCodec {

    String serialize(List<MountainData> mountains);

    List<MountainData> deserialize(String content);
}
