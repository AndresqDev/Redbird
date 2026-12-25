package me.qiooip.lazarus.modules.dtc.api;

import java.util.List;

public interface DtcMessages {

    String prefix();

    List<String> playerUsage();

    List<String> adminUsage();

    List<String> infoMessage();

    List<String> startStarted();

    String message(DtcMessage message);
}
