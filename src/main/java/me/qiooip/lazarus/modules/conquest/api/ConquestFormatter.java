package me.qiooip.lazarus.modules.conquest.api;

import me.qiooip.lazarus.games.conquest.ConquestData;

public interface ConquestFormatter {

    String formatConquest(ConquestData conquest, String message);

    boolean isInteger(String value);
}
