package me.qiooip.lazarus.modules.rankrevive.api;

import java.util.UUID;

public interface RankReviveDeathbans {

    boolean isDeathBanned(UUID uuid);

    void revive(UUID uuid);
}
