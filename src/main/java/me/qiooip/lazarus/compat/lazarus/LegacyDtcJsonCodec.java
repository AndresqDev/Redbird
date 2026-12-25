package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.modules.dtc.storage.DtcJsonCodec;

public final class LegacyDtcJsonCodec implements DtcJsonCodec {

    @Override
    public String serialize(DtcData data) {
        return Lazarus.getInstance().getGson().toJson(data, DtcData.class);
    }

    @Override
    public DtcData deserialize(String content) {
        return Lazarus.getInstance().getGson().fromJson(content, DtcData.class);
    }
}
