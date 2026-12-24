package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.deathban.Deathban;
import me.qiooip.lazarus.modules.deathban.api.DeathbanJsonCodec;
import me.qiooip.lazarus.utils.GsonUtils;

import java.util.Map;
import java.util.UUID;

public final class LegacyDeathbanJsonCodec implements DeathbanJsonCodec {

    @Override
    public String serialize(Map<UUID, Deathban> deathbans) {
        return Lazarus.getInstance().getGson().toJson(deathbans, GsonUtils.DEATHBAN_TYPE);
    }

    @Override
    public Map<UUID, Deathban> deserialize(String content) {
        return Lazarus.getInstance().getGson().fromJson(content, GsonUtils.DEATHBAN_TYPE);
    }
}
