package me.qiooip.lazarus.modules.eotw.api;

import java.util.List;

public interface EotwMessages {

    String prefix();

    String kitPrefix();

    String alreadyRunning();

    String noEotwKoth();

    String timerStarted(int delay);

    String broadcastStart();

    String notRunning();

    String broadcastStop();

    String pvpTimerDisabled();

    String noPermission();

    String consoleOnly();

    String invalidDuration();

    List<String> usage();
}
