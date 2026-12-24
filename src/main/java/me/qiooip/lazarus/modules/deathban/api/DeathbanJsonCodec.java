package me.qiooip.lazarus.modules.deathban.api;

import me.qiooip.lazarus.deathban.Deathban;

import java.util.Map;
import java.util.UUID;

public interface DeathbanJsonCodec {

    String serialize(Map<UUID, Deathban> deathbans);

    Map<UUID, Deathban> deserialize(String content);
}
