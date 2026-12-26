package me.qiooip.lazarus.modules.factions.commands.api;

import java.util.UUID;

public interface FactionsCommandsDeathban {

    boolean isDeathBanned(UUID uuid);

    void revivePlayer(UUID uuid);
}
