package me.qiooip.lazarus.modules.koth.storage;

import me.qiooip.lazarus.games.koth.KothData;

import java.util.List;

public interface KothRepository {

    KothLoadResult load();

    void save(List<KothData> koths);
}
