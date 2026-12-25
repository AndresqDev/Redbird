package me.qiooip.lazarus.modules.mountain.storage;

import me.qiooip.lazarus.games.mountain.MountainData;

import java.util.List;

public interface MountainRepository {

    List<MountainData> load();

    void save(List<MountainData> mountains);
}
