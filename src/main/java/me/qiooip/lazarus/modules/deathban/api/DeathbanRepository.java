package me.qiooip.lazarus.modules.deathban.api;

import me.qiooip.lazarus.deathban.Deathban;

import java.util.Map;
import java.util.UUID;

public interface DeathbanRepository {

    DeathbanLoadResult load();

    void save(Map<UUID, Deathban> deathbans);
}
