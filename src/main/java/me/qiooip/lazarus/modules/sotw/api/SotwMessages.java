package me.qiooip.lazarus.modules.sotw.api;

import java.util.List;

public interface SotwMessages {

    String prefix();

    String kitPrefix();

    String started();

    String ended();

    String notRunning();

    String alreadyRunning();

    String enabled();

    String alreadyEnabled();

    String voidFix();

    String timeStatus();

    String hidePlayersEnabled();

    String hidePlayersDisabled();

    List<String> adminUsage();

    List<String> playerUsage();

    String noPermission();

    String forPlayersOnly();

    String invalidDuration();
}
