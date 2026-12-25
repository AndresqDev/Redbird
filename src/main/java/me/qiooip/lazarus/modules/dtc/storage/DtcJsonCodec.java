package me.qiooip.lazarus.modules.dtc.storage;

import me.qiooip.lazarus.games.dtc.DtcData;

public interface DtcJsonCodec {

    String serialize(DtcData data);

    DtcData deserialize(String content);
}
