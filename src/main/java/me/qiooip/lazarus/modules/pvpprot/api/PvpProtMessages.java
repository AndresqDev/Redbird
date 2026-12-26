package me.qiooip.lazarus.modules.pvpprot.api;

import java.util.List;

public interface PvpProtMessages {

    String prefix();

    String factionPrefix();

    String pvpDenyVictim();

    String pvpDenyAttacker();

    String itemDenyMessage();

    String endPortalTeleportDeny();

    String denyTeleport();

    String teleportDueToClaim();

    String eotwPvpTimerDisabled();

    String noPermission();

    String forPlayersOnly();

    String commandProtectionDisabled();

    String commandNotActive();

    String commandTimeStatus();

    List<String> commandUsage();
}
