package me.qiooip.lazarus.modules.deathmessage.api;

public interface DeathMessageMessages {

    String playerNameFormat();

    String killerNameFormat();

    String message(DeathMessageType type);
}
