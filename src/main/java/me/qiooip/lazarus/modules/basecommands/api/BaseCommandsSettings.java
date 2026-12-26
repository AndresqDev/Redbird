package me.qiooip.lazarus.modules.basecommands.api;

import java.util.List;

public interface BaseCommandsSettings {

    boolean combatTagDisableEnderchests();

    int renameMaxLength();

    List<String> renameBlacklistedWords();

    boolean kitmapModeEnabled();

    boolean kitmapKillstreakEnabled();
}
