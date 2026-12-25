package me.qiooip.lazarus.modules.dtc.storage;

import me.qiooip.lazarus.games.dtc.DtcData;

public interface DtcRepository {

    DtcData load();

    void save(DtcData data);
}
