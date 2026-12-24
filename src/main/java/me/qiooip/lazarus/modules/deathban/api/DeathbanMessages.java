package me.qiooip.lazarus.modules.deathban.api;

import java.util.List;

public interface DeathbanMessages {

    String prefix();

    String message(DeathbanMessage message);

    List<String> deathbanCommandUsage();

    List<String> deathbanCommandCheck();

    List<String> livesUsage();
}
